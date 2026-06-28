package com.example.unifix.ui.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppShellStateTest {
    @Test
    fun roleDashboardTitle_returnsExpectedRoleLabels() {
        assertEquals("Person-in-Charge (PIC)", roleDashboardTitle(UserRole.PIC))
        assertEquals("General Services Unit (GESU)", roleDashboardTitle(UserRole.GESU))
        assertEquals("Maintenance Personnel", roleDashboardTitle(UserRole.PERSONNEL))
        assertEquals("System Admin", roleDashboardTitle(UserRole.ADMIN))
    }

    @Test
    fun roleHomeScreen_returnsExpectedHomeRoute() {
        assertEquals(AppScreen.RequesterHome, roleHomeScreen(UserRole.PIC))
        assertEquals(AppScreen.CoordinatorQueue, roleHomeScreen(UserRole.GESU))
        assertEquals(AppScreen.TechnicianTasks, roleHomeScreen(UserRole.PERSONNEL))
        assertEquals(AppScreen.AdminReports, roleHomeScreen(UserRole.ADMIN))
    }

    @Test
    fun parentScreen_returnsCorrectParentForChildRoutes() {
        assertEquals(AppScreen.RequesterHome, parentScreen(AppScreen.RequesterNewRequest))
        assertEquals(AppScreen.RequesterHome, parentScreen(AppScreen.RequesterRequestDetail))
        assertEquals(AppScreen.CoordinatorQueue, parentScreen(AppScreen.CoordinatorRequestDetail))
        assertEquals(AppScreen.TechnicianTasks, parentScreen(AppScreen.TechnicianTaskDetail))
        assertNull(parentScreen(AppScreen.AdminReports))
        assertNull(parentScreen(AppScreen.RequesterHome))
    }

    @Test
    fun defaultApiBaseUrl_pointsToLaravelApiV1() {
        assertTrue(DefaultApiBaseUrl.startsWith("http://"))
        assertTrue(DefaultApiBaseUrl.endsWith(":8000/api/v1"))
    }
}
