package com.example.unifix.ui.app

import org.junit.Assert.assertEquals
import org.junit.Test

class AppShellStateTest {
    @Test
    fun roleDashboardTitle_returnsExpectedRoleLabels() {
        assertEquals("PIC / Office Representative", roleDashboardTitle(UserRole.PIC))
        assertEquals("GESU Staff / Foreman", roleDashboardTitle(UserRole.GESU))
        assertEquals("Maintenance Personnel", roleDashboardTitle(UserRole.PERSONNEL))
        assertEquals("System Admin", roleDashboardTitle(UserRole.ADMIN))
    }

    @Test
    fun defaultApiBaseUrl_pointsToLocalLaravelApi() {
        assertEquals("http://192.168.254.100:8000/api/v1", DefaultApiBaseUrl)
    }
}
