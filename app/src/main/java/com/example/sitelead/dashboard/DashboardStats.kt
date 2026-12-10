package com.example.sitelead.dashboard

/** Global aggregates across every site; "today" is one LocalDate.toEpochDay() key. */
data class DashboardStats(
    val towerCount: Int = 0,
    val apartmentCount: Int = 0,
    val workersPresentToday: Int = 0,
    val completedTasksToday: Int = 0,
    val totalTasksToday: Int = 0
) {
    val progressPercent: Int
        get() = if (totalTasksToday <= 0) 0
        else (completedTasksToday * 100 / totalTasksToday).coerceIn(0, 100)
    val hasScheduledTasksToday: Boolean get() = totalTasksToday > 0
}
