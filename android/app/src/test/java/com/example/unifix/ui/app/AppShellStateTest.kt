package com.example.unifix.ui.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
    fun defaultApiBaseUrl_pointsToLaravelApiV1() {
        assertTrue(DefaultApiBaseUrl.startsWith("http://"))
        assertTrue(DefaultApiBaseUrl.endsWith(":8000/api/v1"))
    }
}
