package com.example.walk_a_living.data

enum class StepSource {
    SYSTEM,
    DEMO
}

enum class HelpType(val label: String) {
    STUDY_APPLICATION("Study application"),
    JOB_SEARCH("Job search"),
    CV("CV"),
    PRINTING("Printing"),
    OTHER("Other")
}

enum class RequestStatus(val label: String) {
    REQUESTED("Requested"),
    BOOKED("Booked"),
    IN_PROGRESS("In progress"),
    PRINTED("Printed"),
    SUBMITTED("Submitted")
}

enum class AttendanceStatus(val label: String) {
    PENDING("Pending"),
    ATTENDED("Attended"),
    NO_SHOW("No-show")
}

enum class WindowType(val label: String) {
    INSTITUTION("Institution Window"),
    BURSARY("Bursary Deadline"),
    JOB("Job / Learnership Closing")
}

data class ServiceItem(
    val code: String,
    val name: String,
    val unit: String,
    val pointsPerUnit: Int,
    val dailyLimitPerPerson: Int,
    val active: Boolean
)

data class Voucher(
    val id: String = System.currentTimeMillis().toString(),
    val serviceCode: String = "",
    val serviceName: String,
    val quantity: Int = 1,
    val unit: String = "unit",
    val code: String,
    val costPoints: Int,
    val isRedeemed: Boolean = false,
    val redeemedAt: Long? = null,
    val issueDate: Long = System.currentTimeMillis(),
    val expiryDate: Long = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000L),
    val createdAt: Long = System.currentTimeMillis()
)

data class ApplicationWindow(
    val id: String = System.currentTimeMillis().toString(),
    val title: String,
    val type: WindowType,
    val institutionOrEmployer: String,
    val startDate: Long,
    val closingDate: Long,
    val description: String = "",
    val linkedRequestIds: List<String> = emptyList()
)

data class HelpRequest(
    val id: String = System.currentTimeMillis().toString(),
    val firstName: String,
    val phone: String = "",
    val guardianPhone: String = "",
    val helpNeeded: HelpType = HelpType.STUDY_APPLICATION,
    val institutionOrEmployer: String = "",
    val deadline: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L),
    val slotTimestamp: Long? = null,
    val attendance: AttendanceStatus = AttendanceStatus.PENDING,
    val consentNoted: Boolean = true,
    val status: RequestStatus = RequestStatus.REQUESTED,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class StepEntry(
    val steps: Int,
    val source: StepSource,
    val timestamp: Long = System.currentTimeMillis()
)

data class DayData(
    val date: String,
    val steps: Int = 0,
    val countedSteps: Int = 0,
    val pts: Int = 0,
    val baselineSensorSteps: Float = -1f,
    val rawSensorSteps: Float = 0f,
    val isEstimated: Boolean = false,
    val finalized: Boolean = false,
    val entries: List<StepEntry> = emptyList()
)

data class WeekData(
    val weekId: String,
    val startDate: String,
    val endDate: String,
    val totalSteps: Int,
    val totalPts: Int,
    val activeDays: Int,
    val avgStepsPerDay: Int,
    val hasDemo: Boolean,
    val days: List<DayData> = emptyList()
)

data class ConsentState(
    val v: String = "2026-09",
    val at: Long = System.currentTimeMillis(),
    val adult: Boolean = true,
    val steps: Boolean = true,
    val mood: Boolean = false
)

data class AppState(
    val days: Map<String, DayData> = emptyMap(),
    val balance: Int = 0,
    val consent: ConsentState? = null,
    val mood: Map<String, Int> = emptyMap(),
    val give: Int = 0,
    val lastKnownDate: String? = null,
    val simulatedDateOffsetDays: Int = 0,
    val reviewedWeekIds: Set<String> = emptySet(),
    val helpRequests: List<HelpRequest> = emptyList(),
    val applicationWindows: List<ApplicationWindow> = emptyList(),
    val stepsPerPrintedPage: Int = 400,
    val budgetCapRand: Float = 500f,
    val costPerPageRand: Float = 0.50f,
    val totalPagesPrinted: Int = 0,
    val vouchers: List<Voucher> = emptyList(),
    val usedCodes: Set<String> = emptySet()
)

val DEFAULT_APPLICATION_WINDOWS = listOf(
    ApplicationWindow(
        id = "win_may_01",
        title = "TVET & Trades National Intake 2026",
        type = WindowType.INSTITUTION,
        institutionOrEmployer = "TVET Colleges",
        startDate = 1777507200000L,
        closingDate = 1780185600000L,
        description = "Early intake window for vocational, diploma, and artisan certificate applications."
    ),
    ApplicationWindow(
        id = "win_june_01",
        title = "Provincial Health & Care Bursary",
        type = WindowType.BURSARY,
        institutionOrEmployer = "Provincial Health Trust",
        startDate = 1780272000000L,
        closingDate = 1782777600000L,
        description = "Full tuition and book allowance bursary for healthcare and community work qualifications."
    ),
    ApplicationWindow(
        id = "win_july_01",
        title = "Rustenburg Local Admin Youth Learnership",
        type = WindowType.JOB,
        institutionOrEmployer = "Rustenburg Admin",
        startDate = 1782864000000L,
        closingDate = 1785456000000L,
        description = "12-month paid learnership program in municipal administration, IT support, and logistics."
    )
)
