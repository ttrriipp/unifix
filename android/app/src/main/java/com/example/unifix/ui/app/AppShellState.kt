package com.example.unifix.ui.app

const val DefaultApiBaseUrl = "http://192.168.254.100:8000/api/v1"

enum class UserRole {
    PIC,
    GESU,
    PERSONNEL,
    ADMIN,
}

fun roleDashboardTitle(role: UserRole): String {
    return when (role) {
        UserRole.PIC -> "PIC / Office Representative"
        UserRole.GESU -> "GESU Staff / Foreman"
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
