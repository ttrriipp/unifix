package com.example.unifix.ui.app

import com.example.unifix.BuildConfig

val DefaultApiBaseUrl: String = BuildConfig.DEFAULT_API_BASE_URL

enum class UserRole {
    PIC,
    GESU,
    PERSONNEL,
    ADMIN,
}

enum class AppScreen {
    RequesterHome,
    RequesterNewRequest,
    RequesterRequestDetail,
    RequesterFeedback,
    RequesterAccount,
    CoordinatorQueue,
    CoordinatorRequestDetail,
    CoordinatorSchedule,
    CoordinatorReports,
    CoordinatorAccount,
    TechnicianTasks,
    TechnicianTaskDetail,
    TechnicianAccount,
    AdminReports,
    AdminUsers,
    AdminOffices,
    AdminAccount,
}

fun roleDashboardTitle(role: UserRole): String {
    return when (role) {
        UserRole.PIC -> "Person-in-Charge (PIC)"
        UserRole.GESU -> "General Services Unit (GESU)"
        UserRole.PERSONNEL -> "Maintenance Personnel"
        UserRole.ADMIN -> "System Admin"
    }
}

fun roleDashboardSubtitle(role: UserRole): String {
    return when (role) {
        UserRole.PIC -> "Submit requests, track status, and confirm completed work."
        UserRole.GESU -> "Assess, prioritize, schedule, and assign maintenance work."
        UserRole.PERSONNEL -> "View assigned tasks and record work updates."
        UserRole.ADMIN -> "Manage users, master data, and system reports."
    }
}

fun roleHomeScreen(role: UserRole): AppScreen {
    return when (role) {
        UserRole.PIC -> AppScreen.RequesterHome
        UserRole.GESU -> AppScreen.CoordinatorQueue
        UserRole.PERSONNEL -> AppScreen.TechnicianTasks
        UserRole.ADMIN -> AppScreen.AdminReports
    }
}

fun parentScreen(screen: AppScreen): AppScreen? {
    return when (screen) {
        AppScreen.RequesterNewRequest,
        AppScreen.RequesterRequestDetail,
        AppScreen.RequesterFeedback -> AppScreen.RequesterHome
        AppScreen.CoordinatorRequestDetail,
        AppScreen.CoordinatorSchedule -> AppScreen.CoordinatorQueue
        AppScreen.TechnicianTaskDetail -> AppScreen.TechnicianTasks
        // Root-level tabs have no parent (no back button)
        AppScreen.RequesterHome,
        AppScreen.RequesterAccount,
        AppScreen.CoordinatorQueue,
        AppScreen.CoordinatorReports,
        AppScreen.CoordinatorAccount,
        AppScreen.TechnicianTasks,
        AppScreen.TechnicianAccount,
        AppScreen.AdminReports,
        AppScreen.AdminUsers,
        AppScreen.AdminOffices,
        AppScreen.AdminAccount -> null
    }
}
