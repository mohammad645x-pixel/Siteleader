package com.example.sitelead.dashboard

/** Aggregates are scoped to the active site; project progress covers all site HVAC tasks. */
data class DashboardStats(
    val towerCount: Int = 0,
    val apartmentCount: Int = 0,
    val workersPresentToday: Int = 0,
    val completedTasksToday: Int = 0,
    val totalTasksToday: Int = 0,
    val completedTaskCount: Int = 0,
    val totalTaskCount: Int = 0
) {
    val progressPercent: Int
        get() = if (totalTaskCount <= 0) 0
        else (completedTaskCount * 100 / totalTaskCount).coerceIn(0, 100)
    val hasScheduledTasksToday: Boolean get() = totalTasksToday > 0
}
