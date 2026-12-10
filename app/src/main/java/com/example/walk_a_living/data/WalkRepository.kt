package com.example.walk_a_living.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject

class WalkRepository(context: Context, useEncryption: Boolean = false) {
    private val prefs: SharedPreferences = if (useEncryption) {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                "stridebank_encrypted_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            context.deleteSharedPreferences("stridebank_encrypted_prefs")
            try {
                val masterKey = MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()

                EncryptedSharedPreferences.create(
                    context,
                    "stridebank_encrypted_prefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )
            } catch (_: Exception) {
                context.getSharedPreferences("stridebank_prefs", Context.MODE_PRIVATE)
            }
        }
    } else {
        context.getSharedPreferences("stridebank_prefs", Context.MODE_PRIVATE)
    }

    companion object {
        private const val KEY = "stridebank:v1"
    }

    fun loadState(): AppState {
        val raw = prefs.getString(KEY, null) ?: return AppState(applicationWindows = DEFAULT_APPLICATION_WINDOWS)
        return try {
            val json = JSONObject(raw)
            val daysMap = mutableMapOf<String, DayData>()
            if (json.has("days")) {
                val daysObj = json.getJSONObject("days")
                daysObj.keys().forEach { key ->
                    val dObj = daysObj.getJSONObject(key)
                    val entriesList = mutableListOf<StepEntry>()
                    if (dObj.has("entries")) {
                        val eArr = dObj.getJSONArray("entries")
                        for (j in 0 until eArr.length()) {
                            val eObj = eArr.getJSONObject(j)
                            val srcStr = eObj.optString("source", "SYSTEM")
                            val src = if (srcStr == "DEMO") StepSource.DEMO else StepSource.SYSTEM
                            entriesList.add(
                                StepEntry(
                                    steps = eObj.optInt("steps", 0),
                                    source = src,
                                    timestamp = eObj.optLong("timestamp", System.currentTimeMillis())
                                )
                            )
                        }
                    }

                    val totalSteps = dObj.optInt("steps", 0)
                    val counted = dObj.optInt("countedSteps", Math.min(totalSteps, 20000))

                    daysMap[key] = DayData(
                        date = key,
                        steps = totalSteps,
                        countedSteps = counted,
                        pts = dObj.optInt("pts", counted / 100),
                        baselineSensorSteps = dObj.optDouble("baselineSensorSteps", -1.0).toFloat(),
                        rawSensorSteps = dObj.optDouble("rawSensorSteps", 0.0).toFloat(),
                        isEstimated = dObj.optBoolean("isEstimated", false),
                        finalized = dObj.optBoolean("finalized", false),
                        entries = entriesList
                    )
                }
            }

            val balance = json.optInt("balance", 0)

            var consentState: ConsentState? = null
            if (json.has("consent") && !json.isNull("consent")) {
                val cObj = json.getJSONObject("consent")
                consentState = ConsentState(
                    v = cObj.optString("v", "2026-09"),
                    at = cObj.optLong("at", System.currentTimeMillis()),
                    adult = cObj.optBoolean("adult", true),
                    steps = cObj.optBoolean("steps", true),
                    mood = cObj.optBoolean("mood", false)
                )
            }

            val moodMap = mutableMapOf<String, Int>()
            if (json.has("mood")) {
                val moodObj = json.getJSONObject("mood")
                moodObj.keys().forEach { k ->
                    moodMap[k] = moodObj.optInt(k, 0)
                }
            }

            val give = json.optInt("give", 0)
            val lastKnownDate = if (json.has("lastKnownDate") && !json.isNull("lastKnownDate")) json.optString("lastKnownDate") else null
            val simulatedDateOffsetDays = json.optInt("simulatedDateOffsetDays", 0)

            val reviewedWeeks = mutableSetOf<String>()
            if (json.has("reviewedWeekIds")) {
                val rArr = json.getJSONArray("reviewedWeekIds")
                for (i in 0 until rArr.length()) {
                    reviewedWeeks.add(rArr.getString(i))
                }
            }

            val helpRequestsList = mutableListOf<HelpRequest>()
            if (json.has("helpRequests")) {
                val hArr = json.getJSONArray("helpRequests")
                for (i in 0 until hArr.length()) {
                    val hObj = hArr.getJSONObject(i)
                    val helpTypeStr = hObj.optString("helpNeeded", HelpType.STUDY_APPLICATION.name)
                    val helpNeeded = try { HelpType.valueOf(helpTypeStr) } catch (e: Exception) { HelpType.STUDY_APPLICATION }
                    val statusStr = hObj.optString("status", RequestStatus.REQUESTED.name)
                    val status = try { RequestStatus.valueOf(statusStr) } catch (e: Exception) { RequestStatus.REQUESTED }

                    val slotTimestamp = if (hObj.has("slotTimestamp") && !hObj.isNull("slotTimestamp")) hObj.optLong("slotTimestamp") else null
                    val attStr = hObj.optString("attendance", AttendanceStatus.PENDING.name)
                    val attendance = try { AttendanceStatus.valueOf(attStr) } catch (e: Exception) { AttendanceStatus.PENDING }

                    helpRequestsList.add(
                        HelpRequest(
                            id = hObj.optString("id", System.currentTimeMillis().toString()),
                            firstName = hObj.optString("firstName", ""),
                            phone = hObj.optString("phone", ""),
                            guardianPhone = hObj.optString("guardianPhone", ""),
                            helpNeeded = helpNeeded,
                            institutionOrEmployer = hObj.optString("institutionOrEmployer", ""),
                            deadline = hObj.optLong("deadline", System.currentTimeMillis()),
                            slotTimestamp = slotTimestamp,
                            attendance = attendance,
                            consentNoted = hObj.optBoolean("consentNoted", true),
                            status = status,
                            notes = hObj.optString("notes", ""),
                            createdAt = hObj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val windowsList = mutableListOf<ApplicationWindow>()
            if (json.has("applicationWindows")) {
                val wArr = json.getJSONArray("applicationWindows")
                for (i in 0 until wArr.length()) {
                    val wObj = wArr.getJSONObject(i)
                    val typeStr = wObj.optString("type", WindowType.INSTITUTION.name)
                    val type = try { WindowType.valueOf(typeStr) } catch (e: Exception) { WindowType.INSTITUTION }

                    val lList = mutableListOf<String>()
                    if (wObj.has("linkedRequestIds")) {
                        val lArr = wObj.getJSONArray("linkedRequestIds")
                        for (j in 0 until lArr.length()) {
                            lList.add(lArr.getString(j))
                        }
                    }

                    windowsList.add(
                        ApplicationWindow(
                            id = wObj.optString("id", System.currentTimeMillis().toString()),
                            title = wObj.optString("title", ""),
                            type = type,
                            institutionOrEmployer = wObj.optString("institutionOrEmployer", ""),
                            startDate = wObj.optLong("startDate", System.currentTimeMillis()),
                            closingDate = wObj.optLong("closingDate", System.currentTimeMillis() + 14 * 86400000L),
                            description = wObj.optString("description", ""),
                            linkedRequestIds = lList
                        )
                    )
                }
            }

            val finalWindows = if (windowsList.isEmpty()) DEFAULT_APPLICATION_WINDOWS else windowsList

            val stepsPerPrintedPage = json.optInt("stepsPerPrintedPage", 400)
            val budgetCapRand = json.optDouble("budgetCapRand", 500.0).toFloat()
            val costPerPageRand = json.optDouble("costPerPageRand", 0.50).toFloat()
            val totalPagesPrinted = json.optInt("totalPagesPrinted", 0)

            val vouchersList = mutableListOf<Voucher>()
            if (json.has("vouchers")) {
                val vArr = json.getJSONArray("vouchers")
                for (i in 0 until vArr.length()) {
                    val vObj = vArr.getJSONObject(i)
                    val now = System.currentTimeMillis()
                    vouchersList.add(
                        Voucher(
                            id = vObj.optString("id", now.toString()),
                            serviceCode = vObj.optString("serviceCode", ""),
                            serviceName = vObj.optString("serviceName", ""),
                            quantity = vObj.optInt("quantity", 1),
                            unit = vObj.optString("unit", "unit"),
                            code = vObj.optString("code", ""),
                            costPoints = vObj.optInt("costPoints", 0),
                            isRedeemed = vObj.optBoolean("isRedeemed", false),
                            redeemedAt = if (vObj.has("redeemedAt") && !vObj.isNull("redeemedAt")) vObj.optLong("redeemedAt") else null,
                            issueDate = vObj.optLong("issueDate", vObj.optLong("createdAt", now)),
                            expiryDate = vObj.optLong("expiryDate", now + (7L * 24 * 60 * 60 * 1000L)),
                            createdAt = vObj.optLong("createdAt", now)
                        )
                    )
                }
            }

            val usedCodesSet = mutableSetOf<String>()
            if (json.has("usedCodes")) {
                val uArr = json.getJSONArray("usedCodes")
                for (i in 0 until uArr.length()) {
                    usedCodesSet.add(uArr.getString(i))
                }
            }

            AppState(
                days = daysMap,
                balance = balance,
                consent = consentState,
                mood = moodMap,
                give = give,
                lastKnownDate = lastKnownDate,
                simulatedDateOffsetDays = simulatedDateOffsetDays,
                reviewedWeekIds = reviewedWeeks,
                helpRequests = helpRequestsList,
                applicationWindows = finalWindows,
                stepsPerPrintedPage = stepsPerPrintedPage,
                budgetCapRand = budgetCapRand,
                costPerPageRand = costPerPageRand,
                totalPagesPrinted = totalPagesPrinted,
                vouchers = vouchersList,
                usedCodes = usedCodesSet
            )
        } catch (e: Exception) {
            AppState(applicationWindows = DEFAULT_APPLICATION_WINDOWS)
        }
    }

    fun saveState(state: AppState) {
        try {
            val json = JSONObject()
            val daysObj = JSONObject()
            state.days.forEach { (k, v) ->
                val dObj = JSONObject()
                dObj.put("steps", v.steps)
                dObj.put("countedSteps", v.countedSteps)
                dObj.put("pts", v.pts)
                dObj.put("baselineSensorSteps", v.baselineSensorSteps.toDouble())
                dObj.put("rawSensorSteps", v.rawSensorSteps.toDouble())
                dObj.put("isEstimated", v.isEstimated)
                dObj.put("finalized", v.finalized)

                val eArr = JSONArray()
                v.entries.forEach { e ->
                    val eObj = JSONObject()
                    eObj.put("steps", e.steps)
                    eObj.put("source", e.source.name)
                    eObj.put("timestamp", e.timestamp)
                    eArr.put(eObj)
                }
                dObj.put("entries", eArr)

                daysObj.put(k, dObj)
            }
            json.put("days", daysObj)
            json.put("balance", state.balance)

            if (state.consent != null) {
                val cObj = JSONObject()
                cObj.put("v", state.consent.v)
                cObj.put("at", state.consent.at)
                cObj.put("adult", state.consent.adult)
                cObj.put("steps", state.consent.steps)
                cObj.put("mood", state.consent.mood)
                json.put("consent", cObj)
            } else {
                json.put("consent", JSONObject.NULL)
            }

            val moodObj = JSONObject()
            state.mood.forEach { (k, v) -> moodObj.put(k, v) }
            json.put("mood", moodObj)

            json.put("give", state.give)
            if (state.lastKnownDate != null) {
                json.put("lastKnownDate", state.lastKnownDate)
            }
            json.put("simulatedDateOffsetDays", state.simulatedDateOffsetDays)

            val rArr = JSONArray()
            state.reviewedWeekIds.forEach { rArr.put(it) }
            json.put("reviewedWeekIds", rArr)

            val hArr = JSONArray()
            state.helpRequests.forEach { req ->
                val hObj = JSONObject()
                hObj.put("id", req.id)
                hObj.put("firstName", req.firstName)
                hObj.put("phone", req.phone)
                hObj.put("guardianPhone", req.guardianPhone)
                hObj.put("helpNeeded", req.helpNeeded.name)
                hObj.put("institutionOrEmployer", req.institutionOrEmployer)
                hObj.put("deadline", req.deadline)
                if (req.slotTimestamp != null) {
                    hObj.put("slotTimestamp", req.slotTimestamp)
                }
                hObj.put("attendance", req.attendance.name)
                hObj.put("consentNoted", req.consentNoted)
                hObj.put("status", req.status.name)
                hObj.put("notes", req.notes)
                hObj.put("createdAt", req.createdAt)
                hArr.put(hObj)
            }
            json.put("helpRequests", hArr)

            val wArr = JSONArray()
            state.applicationWindows.forEach { win ->
                val wObj = JSONObject()
                wObj.put("id", win.id)
                wObj.put("title", win.title)
                wObj.put("type", win.type.name)
                wObj.put("institutionOrEmployer", win.institutionOrEmployer)
                wObj.put("startDate", win.startDate)
                wObj.put("closingDate", win.closingDate)
                wObj.put("description", win.description)

                val lArr = JSONArray()
                win.linkedRequestIds.forEach { lArr.put(it) }
                wObj.put("linkedRequestIds", lArr)

                wArr.put(wObj)
            }
            json.put("applicationWindows", wArr)

            json.put("stepsPerPrintedPage", state.stepsPerPrintedPage)
            json.put("budgetCapRand", state.budgetCapRand.toDouble())
            json.put("costPerPageRand", state.costPerPageRand.toDouble())
            json.put("totalPagesPrinted", state.totalPagesPrinted)

            val vArr = JSONArray()
            state.vouchers.forEach { v ->
                val vObj = JSONObject()
                vObj.put("id", v.id)
                vObj.put("serviceCode", v.serviceCode)
                vObj.put("serviceName", v.serviceName)
                vObj.put("quantity", v.quantity)
                vObj.put("unit", v.unit)
                vObj.put("code", v.code)
                vObj.put("costPoints", v.costPoints)
                vObj.put("isRedeemed", v.isRedeemed)
                if (v.redeemedAt != null) {
                    vObj.put("redeemedAt", v.redeemedAt)
                }
                vObj.put("issueDate", v.issueDate)
                vObj.put("expiryDate", v.expiryDate)
                vObj.put("createdAt", v.createdAt)
                vArr.put(vObj)
            }
            json.put("vouchers", vArr)

            val uArr = JSONArray()
            state.usedCodes.forEach { uArr.put(it) }
            json.put("usedCodes", uArr)

            prefs.edit().putString(KEY, json.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearState() {
        prefs.edit().clear().apply()
    }
}
