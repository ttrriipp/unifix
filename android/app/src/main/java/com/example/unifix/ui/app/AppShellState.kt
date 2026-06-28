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
    RequesterRequests,
    RequesterRequestDetail,
    RequesterFeedback,
    CoordinatorHome,
    CoordinatorQueue,
    CoordinatorRequestDetail,
    CoordinatorSchedule,
    CoordinatorReports,
    TechnicianHome,
    TechnicianTasks,
    TechnicianTaskDetail,
    AdminHome,
    AdminReports,
}

fun roleDashboardTitle(role: UserRole): String {
    return when (role) {
        UserRole.PIC -> "Requester"
        UserRole.GESU -> "Maintenance Coordinator"
        UserRole.PERSONNEL -> "Technician"
        UserRole.ADMIN -> "Admin"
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
        UserRole.GESU -> AppScreen.CoordinatorHome
        UserRole.PERSONNEL -> AppScreen.TechnicianHome
        UserRole.ADMIN -> AppScreen.AdminHome
    }
}

fun parentScreen(screen: AppScreen): AppScreen? {
    return when (screen) {
        AppScreen.RequesterNewRequest,
        AppScreen.RequesterRequests,
        AppScreen.RequesterRequestDetail,
        AppScreen.RequesterFeedback -> AppScreen.RequesterHome
        AppScreen.CoordinatorQueue,
        AppScreen.CoordinatorReports -> AppScreen.CoordinatorHome
        AppScreen.CoordinatorRequestDetail,
        AppScreen.CoordinatorSchedule -> AppScreen.CoordinatorQueue
        AppScreen.TechnicianTasks -> AppScreen.TechnicianHome
        AppScreen.TechnicianTaskDetail -> AppScreen.TechnicianTasks
        AppScreen.AdminReports -> AppScreen.AdminHome
        AppScreen.RequesterHome,
        AppScreen.CoordinatorHome,
        AppScreen.TechnicianHome,
        AppScreen.AdminHome -> null
    }
}
