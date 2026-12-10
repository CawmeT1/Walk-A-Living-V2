package com.example.walk_a_living.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.walk_a_living.config.AppConfig
import com.example.walk_a_living.data.ApplicationWindow
import com.example.walk_a_living.data.AppState
import com.example.walk_a_living.data.AttendanceStatus
import com.example.walk_a_living.data.ConsentState
import com.example.walk_a_living.data.DayData
import com.example.walk_a_living.data.HelpRequest
import com.example.walk_a_living.data.HelpType
import com.example.walk_a_living.data.MidnightSnapshotWorker
import com.example.walk_a_living.data.RequestStatus
import com.example.walk_a_living.data.ServiceItem
import com.example.walk_a_living.data.StepEntry
import com.example.walk_a_living.data.StepRepository
import com.example.walk_a_living.data.StepSource
import com.example.walk_a_living.data.Voucher
import com.example.walk_a_living.data.WalkRepository
import com.example.walk_a_living.data.WeekData
import com.example.walk_a_living.data.WindowType
import com.example.walk_a_living.utils.CodeGenerator
import com.example.walk_a_living.utils.CodeVerificationResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WalkViewModel(application: Application) : AndroidViewModel(application) {
    val isHelperVariant: Boolean = application.packageName.contains("helper")
    private val repository = WalkRepository(application, useEncryption = isHelperVariant)
    val stepRepository = StepRepository(application)

    private val _appState = MutableStateFlow(repository.loadState())
    val appState: StateFlow<AppState> = _appState.asStateFlow()

    private val _toastFlow = MutableSharedFlow<String>()
    val toastFlow: SharedFlow<String> = _toastFlow.asSharedFlow()

    private val _showConsentDialog = MutableStateFlow(_appState.value.consent == null)
    val showConsentDialog: StateFlow<Boolean> = _showConsentDialog.asStateFlow()

    val hasStepPermission: StateFlow<Boolean> = stepRepository.hasPermission
    val isSensorAvailable: StateFlow<Boolean> = stepRepository.isSensorAvailable

    init {
        viewModelScope.launch {
            if (!isHelperVariant) {
                MidnightSnapshotWorker.scheduleMidnightWorker(application)
                checkStepPermissionAndStart()
                checkDailyReset()
            }
        }
    }

    companion object {
        const val RATE = 100
        const val CAP = 20000
        const val GOAL = 10000
        const val GOAL_PTS = 1000
        const val CONSENT_VERSION = "2026-09"
    }

    fun getTodayLocalDate(): String {
        val cal = Calendar.getInstance()
        val offset = _appState.value.simulatedDateOffsetDays
        if (offset != 0) {
            cal.add(Calendar.DAY_OF_YEAR, offset)
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.CANADA).format(cal.time)
    }

    fun emitToast(msg: String) {
        viewModelScope.launch {
            _toastFlow.emit(msg)
        }
    }

    private fun updateState(transform: (AppState) -> AppState) {
        val newState = transform(_appState.value)
        _appState.value = newState
        repository.saveState(newState)
    }

    fun openConsentDialog() {
        _showConsentDialog.value = true
    }

    fun closeConsentDialog() {
        _showConsentDialog.value = false
    }

    fun checkDailyReset(rawSensorSteps: Float = -1f) {
        if (isHelperVariant) return
        val todayStr = getTodayLocalDate()
        val currentState = _appState.value
        val lastDate = currentState.lastKnownDate

        if (lastDate == null) {
            val initialDay = DayData(
                date = todayStr,
                baselineSensorSteps = rawSensorSteps,
                rawSensorSteps = if (rawSensorSteps >= 0f) rawSensorSteps else 0f
            )
            updateState { it.copy(
                days = it.days + (todayStr to initialDay),
                lastKnownDate = todayStr
            ) }
            return
        }

        if (todayStr != lastDate) {
            val updatedDays = currentState.days.toMutableMap()
            val lastDay = updatedDays[lastDate] ?: DayData(date = lastDate)

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CANADA)
            val lastCal = Calendar.getInstance().apply { time = sdf.parse(lastDate) ?: Date() }
            val todayCal = Calendar.getInstance().apply { time = sdf.parse(todayStr) ?: Date() }
            val diffMillis = todayCal.timeInMillis - lastCal.timeInMillis
            val diffDays = (diffMillis / (1000 * 60 * 60 * 24)).toInt()

            if (diffDays > 1) {
                updatedDays[lastDate] = lastDay.copy(
                    isEstimated = true,
                    finalized = true
                )
            } else {
                updatedDays[lastDate] = lastDay.copy(finalized = true)
            }

            val newDay = DayData(
                date = todayStr,
                steps = 0,
                countedSteps = 0,
                pts = 0,
                baselineSensorSteps = rawSensorSteps,
                rawSensorSteps = if (rawSensorSteps >= 0f) rawSensorSteps else 0f
            )
            updatedDays[todayStr] = newDay

            updateState { it.copy(
                days = updatedDays,
                lastKnownDate = todayStr
            ) }

            emitToast("New day ($todayStr): Display reset to 0 steps. Total points & pot kept.")
        }
    }

    fun onSensorStepsReceived(currentRawSteps: Float) {
        if (isHelperVariant) return
        checkDailyReset(currentRawSteps)
        val todayStr = getTodayLocalDate()
        val currentState = _appState.value
        val todayData = currentState.days[todayStr] ?: DayData(date = todayStr, baselineSensorSteps = currentRawSteps)

        val baseline = todayData.baselineSensorSteps
        val lastRaw = todayData.rawSensorSteps

        if (baseline < 0f) {
            val updatedToday = todayData.copy(
                baselineSensorSteps = currentRawSteps,
                rawSensorSteps = currentRawSteps
            )
            updateState { it.copy(days = it.days + (todayStr to updatedToday)) }
            return
        }

        if (currentRawSteps < baseline) {
            val updatedToday = todayData.copy(
                baselineSensorSteps = currentRawSteps,
                rawSensorSteps = currentRawSteps
            )
            updateState { it.copy(days = it.days + (todayStr to updatedToday)) }
            emitToast("Phone restart detected. Kept today's steps & reset sensor baseline.")
            return
        }

        val delta = (currentRawSteps - Math.max(baseline, lastRaw)).toInt()
        if (delta > 0 && delta < 10000) {
            addSystemSteps(delta, currentRawSteps)
        } else {
            val updatedToday = todayData.copy(rawSensorSteps = currentRawSteps)
            updateState { it.copy(days = it.days + (todayStr to updatedToday)) }
        }
    }

    fun checkStepPermissionAndStart() {
        if (isHelperVariant) return
        if (_appState.value.consent == null) {
            openConsentDialog()
            return
        }
        val hasPerm = stepRepository.checkPermission()
        if (hasPerm) {
            stepRepository.startListening { sensorDelta ->
                addSystemSteps(sensorDelta)
            }
        }
    }

    fun addSystemSteps(n: Int, currentRawSteps: Float = -1f) {
        if (isHelperVariant) return
        addStepsInternal(n, StepSource.SYSTEM, currentRawSteps)
    }

    fun addDemoSteps(n: Int) {
        if (isHelperVariant) return
        if (!AppConfig.ENABLE_DEMO_MANUAL_ENTRY) {
            emitToast("Demo entry is disabled")
            return
        }
        if (n < 1 || n > 30000) {
            emitToast("Enter between 1 and 30,000 steps")
            return
        }
        addStepsInternal(n, StepSource.DEMO)
    }

    private fun addStepsInternal(n: Int, source: StepSource, currentRawSteps: Float = -1f) {
        if (isHelperVariant) return
        val currentConsent = _appState.value.consent
        if (currentConsent == null) {
            openConsentDialog()
            return
        }

        if (n < 1) return

        checkDailyReset(currentRawSteps)
        val todayStr = getTodayLocalDate()
        val currentState = _appState.value
        val d = currentState.days[todayStr] ?: DayData(date = todayStr)

        val newSteps = d.steps + n
        val newCounted = Math.min(newSteps, CAP)
        val newPts = newCounted / RATE
        val gain = newPts - d.pts

        val newEntry = StepEntry(steps = n, source = source)
        val updatedDay = d.copy(
            steps = newSteps,
            countedSteps = newCounted,
            pts = newPts,
            rawSensorSteps = if (currentRawSteps >= 0f) currentRawSteps else d.rawSensorSteps,
            entries = d.entries + newEntry
        )

        val updatedDays = currentState.days.toMutableMap()
        updatedDays[todayStr] = updatedDay

        updateState { state ->
            state.copy(
                days = updatedDays,
                balance = state.balance + gain
            )
        }

        val tagStr = if (source == StepSource.DEMO) " [Demo]" else ""
        val toastMsg = when {
            gain > 0 -> "+${String.format(Locale.US, "%,d", n)} steps, +$gain points$tagStr"
            newSteps >= CAP -> "Daily cap reached (20,000 steps max per day)$tagStr"
            else -> "+${String.format(Locale.US, "%,d", n)} steps added$tagStr"
        }
        emitToast(toastMsg)
    }

    fun simulateNextDay() {
        if (isHelperVariant || !AppConfig.ENABLE_DEMO_MANUAL_ENTRY) return
        updateState { it.copy(simulatedDateOffsetDays = it.simulatedDateOffsetDays + 1) }
        checkDailyReset()
    }

    fun simulatePhoneRestart() {
        if (isHelperVariant || !AppConfig.ENABLE_DEMO_MANUAL_ENTRY) return
        val todayStr = getTodayLocalDate()
        val todayData = _appState.value.days[todayStr] ?: DayData(date = todayStr)
        val updatedToday = todayData.copy(
            baselineSensorSteps = 0f,
            rawSensorSteps = 0f
        )
        updateState { it.copy(days = it.days + (todayStr to updatedToday)) }
        emitToast("Simulated phone restart! Baseline reset to 0.")
    }

    fun givePoints(amount: Int): Pair<String, String>? {
        val state = _appState.value
        if (state.balance < amount) {
            emitToast("Not enough points in your balance")
            return null
        }

        val (cleanCode, formattedCode) = CodeGenerator.generateDonationCode(amount)

        updateState {
            it.copy(
                balance = it.balance - amount,
                give = it.give + amount
            )
        }
        emitToast("Thank you! $amount points donated. Code: $formattedCode")
        return Pair(cleanCode, formattedCode)
    }

    fun updatePotSettings(stepsPerPage: Int, budgetCap: Float, costPerPage: Float) {
        if (stepsPerPage < 100 || budgetCap < 0f || costPerPage <= 0f) {
            emitToast("Please enter valid positive numbers")
            return
        }
        updateState {
            it.copy(
                stepsPerPrintedPage = stepsPerPage,
                budgetCapRand = budgetCap,
                costPerPageRand = costPerPage
            )
        }
        emitToast("Printing Pot settings updated")
    }

    fun markPagesPrintedForRequest(requestId: String?, pageCount: Int) {
        if (pageCount <= 0) {
            emitToast("Enter a valid number of pages")
            return
        }
        val state = _appState.value
        val pointsPerPage = Math.max(1, state.stepsPerPrintedPage / 100)
        val maxPagesCap = if (state.costPerPageRand > 0f) (state.budgetCapRand / state.costPerPageRand).toInt() else 1000
        val rawPagesFunded = state.give / pointsPerPage
        val pagesFunded = Math.min(rawPagesFunded, maxPagesCap)
        val availablePages = Math.max(0, pagesFunded - state.totalPagesPrinted)

        if (pageCount > availablePages) {
            emitToast("Cannot print $pageCount pages — only $availablePages funded pages available in pot!")
            return
        }

        updateState { s ->
            val updatedRequests = if (requestId != null) {
                s.helpRequests.map { req ->
                    if (req.id == requestId) req.copy(status = RequestStatus.PRINTED) else req
                }
            } else s.helpRequests

            s.copy(
                totalPagesPrinted = s.totalPagesPrinted + pageCount,
                helpRequests = updatedRequests
            )
        }
        emitToast("$pageCount pages marked printed and deducted from pot!")
    }

    fun redeemServiceItemVoucher(
        service: ServiceItem,
        quantity: Int
    ): Voucher? {
        val state = _appState.value
        if (quantity < 1) {
            emitToast("Select a valid quantity")
            return null
        }

        val totalCost = service.pointsPerUnit * quantity
        if (state.balance < totalCost) {
            emitToast("Not enough points! Need $totalCost points.")
            return null
        }

        val todayStr = getTodayLocalDate()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CANADA)
        val todayStartMillis = try { sdf.parse(todayStr)?.time ?: 0L } catch (e: Exception) { 0L }

        val todayUnitsRedeemed = state.vouchers
            .filter { it.serviceCode == service.code && it.issueDate >= todayStartMillis }
            .sumOf { it.quantity }

        if (todayUnitsRedeemed + quantity > service.dailyLimitPerPerson) {
            val remainingLimit = Math.max(0, service.dailyLimitPerPerson - todayUnitsRedeemed)
            emitToast("Daily limit reached for ${service.name}! Only $remainingLimit ${service.unit}(s) remaining today.")
            return null
        }

        val (cleanCode, formattedCode) = CodeGenerator.generateVoucherCode(service.code, quantity)
        val now = System.currentTimeMillis()
        val expiry = now + (7L * 24 * 60 * 60 * 1000L)

        val newVoucher = Voucher(
            id = now.toString(),
            serviceCode = service.code,
            serviceName = service.name,
            quantity = quantity,
            unit = service.unit,
            code = formattedCode,
            costPoints = totalCost,
            isRedeemed = false,
            issueDate = now,
            expiryDate = expiry,
            createdAt = now
        )

        updateState { s ->
            s.copy(
                balance = s.balance - totalCost,
                vouchers = listOf(newVoucher) + s.vouchers
            )
        }

        emitToast("Voucher generated: $formattedCode")
        return newVoucher
    }



    fun fulfilVoucherCode(
        cleanCode: String,
        quantity: Int,
        fromPot: Boolean
    ) {
        val state = _appState.value
        if (state.usedCodes.contains(cleanCode)) {
            emitToast("✕ Code already used!")
            return
        }

        if (fromPot) {
            val pointsPerPage = Math.max(1, state.stepsPerPrintedPage / 100)
            val maxPagesCap = if (state.costPerPageRand > 0f) (state.budgetCapRand / state.costPerPageRand).toInt() else 1000
            val rawPagesFunded = state.give / pointsPerPage
            val pagesFunded = Math.min(rawPagesFunded, maxPagesCap)
            val availablePages = Math.max(0, pagesFunded - state.totalPagesPrinted)

            if (quantity > availablePages) {
                emitToast("Cannot fulfil from pot — only $availablePages pages available in pot!")
                return
            }

            updateState { s ->
                val updatedVouchers = s.vouchers.map { v ->
                    if (CodeGenerator.cleanCode(v.code) == cleanCode) {
                        v.copy(isRedeemed = true, redeemedAt = System.currentTimeMillis())
                    } else v
                }
                s.copy(
                    totalPagesPrinted = s.totalPagesPrinted + quantity,
                    vouchers = updatedVouchers,
                    usedCodes = s.usedCodes + cleanCode
                )
            }
            emitToast("✓ Fulfilled $quantity units from Community Pot! Marked used.")
        } else {
            updateState { s ->
                val updatedVouchers = s.vouchers.map { v ->
                    if (CodeGenerator.cleanCode(v.code) == cleanCode) {
                        v.copy(isRedeemed = true, redeemedAt = System.currentTimeMillis())
                    } else v
                }
                s.copy(
                    totalPagesPrinted = s.totalPagesPrinted + quantity,
                    vouchers = updatedVouchers,
                    usedCodes = s.usedCodes + cleanCode
                )
            }
            emitToast("✓ Fulfilled $quantity units! Code marked used.")
        }
    }

    fun declineVoucherOutOfStock(cleanCode: String) {
        emitToast("Out of stock. Voucher stays valid until it expires and is not marked used.")
    }

    fun verifyAndRedeemCode(rawInputCode: String) {
        val state = _appState.value
        val result = CodeGenerator.verifyAndDecodeCode(rawInputCode, state.usedCodes)

        when (result) {
            is CodeVerificationResult.ValidDonation -> {
                updateState { s ->
                    s.copy(
                        give = s.give + result.points,
                        usedCodes = s.usedCodes + result.cleanCode
                    )
                }
                emitToast("✓ Valid Donation Code (${result.formattedCode})! +${result.points} pts added to pot.")
            }

            is CodeVerificationResult.ValidVoucher -> {
                updateState { s ->
                    val updatedVouchers = s.vouchers.map { v ->
                        if (CodeGenerator.cleanCode(v.code) == result.cleanCode) {
                            v.copy(isRedeemed = true, redeemedAt = System.currentTimeMillis())
                        } else v
                    }
                    s.copy(
                        vouchers = updatedVouchers,
                        usedCodes = s.usedCodes + result.cleanCode
                    )
                }
                emitToast("✓ Valid Voucher Code (${result.formattedCode})! Service: ${result.serviceCode}. Marked used.")
            }

            is CodeVerificationResult.AlreadyUsed -> {
                emitToast("✕ Code already used and rejected!")
            }

            is CodeVerificationResult.Expired -> {
                emitToast("✕ Code expired (exceeded 7-day issue limit)!")
            }

            is CodeVerificationResult.InvalidChecksum -> {
                emitToast("✕ Invalid checksum (tampered code)!")
            }

            is CodeVerificationResult.InvalidFormat -> {
                emitToast("✕ Invalid code format!")
            }
        }
    }

    fun saveConsent(adult: Boolean, steps: Boolean, mood: Boolean) {
        val consent = ConsentState(
            v = CONSENT_VERSION,
            at = System.currentTimeMillis(),
            adult = adult,
            steps = steps,
            mood = mood
        )
        updateState { it.copy(consent = consent) }
        closeConsentDialog()
        emitToast("Consent choices saved")

        checkStepPermissionAndStart()
    }

    fun withdrawConsent() {
        stepRepository.stopListening()
        repository.clearState()
        _appState.value = AppState()
        closeConsentDialog()
        _showConsentDialog.value = true
        emitToast("All local data deleted and app reset")
    }

    fun recordMood(moodIndex: Int) {
        val state = _appState.value
        if (state.consent == null || !state.consent.mood) return
        val k = getTodayLocalDate()
        val updatedMood = state.mood.toMutableMap()
        updatedMood[k] = moodIndex
        updateState { it.copy(mood = updatedMood) }
    }

    fun dismissWeekReviewCard(weekId: String) {
        updateState { it.copy(reviewedWeekIds = it.reviewedWeekIds + weekId) }
    }

    fun get8WeeksHistory(): List<WeekData> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CANADA)
        val todayStr = getTodayLocalDate()
        val todayCal = Calendar.getInstance().apply { time = sdf.parse(todayStr) ?: Date() }

        val currentWeekMonday = todayCal.clone() as Calendar
        val dayOfWeek = currentWeekMonday.get(Calendar.DAY_OF_WEEK)
        val daysFromMonday = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - Calendar.MONDAY
        currentWeekMonday.add(Calendar.DAY_OF_YEAR, -daysFromMonday)

        val weeksList = mutableListOf<WeekData>()

        for (w in 0 until 8) {
            val monday = (currentWeekMonday.clone() as Calendar).apply {
                add(Calendar.WEEK_OF_YEAR, -w)
            }
            val sunday = (monday.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 6)
            }

            val mondayStr = sdf.format(monday.time)
            val sundayStr = sdf.format(sunday.time)
            val weekId = "$mondayStr-to-$sundayStr"

            val weekDays = mutableListOf<DayData>()
            var totalSteps = 0
            var totalPts = 0
            var activeDays = 0
            var hasDemo = false

            for (d in 0..6) {
                val dayCal = (monday.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, d) }
                val dateKey = sdf.format(dayCal.time)
                val dayData = _appState.value.days[dateKey] ?: DayData(date = dateKey)
                weekDays.add(dayData)

                totalSteps += dayData.steps
                totalPts += dayData.pts
                if (dayData.steps >= 3000) activeDays++
                if (dayData.entries.any { it.source == StepSource.DEMO }) hasDemo = true
            }

            val avgSteps = totalSteps / 7

            weeksList.add(
                WeekData(
                    weekId = weekId,
                    startDate = mondayStr,
                    endDate = sundayStr,
                    totalSteps = totalSteps,
                    totalPts = totalPts,
                    activeDays = activeDays,
                    avgStepsPerDay = avgSteps,
                    hasDemo = hasDemo,
                    days = weekDays
                )
            )
        }

        return weeksList
    }

    fun getLastWeekReviewData(): WeekData? {
        val history = get8WeeksHistory()
        if (history.size < 2) return null
        val lastWeek = history[1]
        if (_appState.value.reviewedWeekIds.contains(lastWeek.weekId)) return null
        return lastWeek
    }

    // Help Desk Operations
    fun addHelpRequest(
        firstName: String,
        phone: String,
        guardianPhone: String,
        helpNeeded: HelpType,
        institutionOrEmployer: String,
        deadline: Long,
        slotTimestamp: Long?,
        consentNoted: Boolean,
        notes: String = ""
    ) {
        if (firstName.isBlank()) {
            emitToast("Please enter a first name")
            return
        }
        if (!consentNoted) {
            emitToast("Consent must be noted")
            return
        }
        val newReq = HelpRequest(
            id = System.currentTimeMillis().toString(),
            firstName = firstName.trim(),
            phone = phone.trim(),
            guardianPhone = guardianPhone.trim(),
            helpNeeded = helpNeeded,
            institutionOrEmployer = institutionOrEmployer.trim(),
            deadline = deadline,
            slotTimestamp = slotTimestamp,
            attendance = AttendanceStatus.PENDING,
            consentNoted = consentNoted,
            status = if (slotTimestamp != null) RequestStatus.BOOKED else RequestStatus.REQUESTED,
            notes = notes.trim()
        )
        updateState { it.copy(helpRequests = it.helpRequests + newReq) }
        emitToast("Request added for ${newReq.firstName}")
    }

    fun updateHelpRequest(
        id: String,
        firstName: String,
        phone: String,
        guardianPhone: String,
        helpNeeded: HelpType,
        institutionOrEmployer: String,
        deadline: Long,
        slotTimestamp: Long?,
        attendance: AttendanceStatus,
        consentNoted: Boolean,
        status: RequestStatus,
        notes: String = ""
    ) {
        if (firstName.isBlank()) {
            emitToast("Please enter a first name")
            return
        }
        updateState { state ->
            val updated = state.helpRequests.map { req ->
                if (req.id == id) {
                    req.copy(
                        firstName = firstName.trim(),
                        phone = phone.trim(),
                        guardianPhone = guardianPhone.trim(),
                        helpNeeded = helpNeeded,
                        institutionOrEmployer = institutionOrEmployer.trim(),
                        deadline = deadline,
                        slotTimestamp = slotTimestamp,
                        attendance = attendance,
                        consentNoted = consentNoted,
                        status = status,
                        notes = notes.trim()
                    )
                } else req
            }
            state.copy(helpRequests = updated)
        }
        emitToast("Request updated")
    }

    fun updateAttendanceStatus(id: String, attendance: AttendanceStatus) {
        updateState { state ->
            val updated = state.helpRequests.map { req ->
                if (req.id == id) req.copy(attendance = attendance) else req
            }
            state.copy(helpRequests = updated)
        }
        emitToast("Marked as ${attendance.label}")
    }

    fun updateHelpRequestStatus(id: String, newStatus: RequestStatus) {
        updateState { state ->
            val updated = state.helpRequests.map { req ->
                if (req.id == id) req.copy(status = newStatus) else req
            }
            state.copy(helpRequests = updated)
        }
        emitToast("Status changed to ${newStatus.label}")
    }

    fun deleteHelpRequest(id: String) {
        updateState { state ->
            state.copy(helpRequests = state.helpRequests.filterNot { it.id == id })
        }
        emitToast("Request deleted")
    }

    // Application Windows Operations
    fun addApplicationWindow(
        title: String,
        type: WindowType,
        institutionOrEmployer: String,
        startDate: Long,
        closingDate: Long,
        description: String,
        linkedRequestIds: List<String>
    ) {
        if (title.isBlank()) {
            emitToast("Please enter a title")
            return
        }
        val newWin = ApplicationWindow(
            id = System.currentTimeMillis().toString(),
            title = title.trim(),
            type = type,
            institutionOrEmployer = institutionOrEmployer.trim(),
            startDate = startDate,
            closingDate = closingDate,
            description = description.trim(),
            linkedRequestIds = linkedRequestIds
        )
        updateState { it.copy(applicationWindows = it.applicationWindows + newWin) }
        emitToast("Application window added")
    }

    fun deleteApplicationWindow(id: String) {
        updateState { state ->
            state.copy(applicationWindows = state.applicationWindows.filterNot { it.id == id })
        }
        emitToast("Window deleted")
    }

    override fun onCleared() {
        super.onCleared()
        stepRepository.stopListening()
    }
}
