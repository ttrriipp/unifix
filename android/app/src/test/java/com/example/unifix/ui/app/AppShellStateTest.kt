package com.example.unifix.ui.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppShellStateTest {
    @Test
    fun roleDashboardTitle_returnsExpectedRoleLabels() {
        assertEquals("Requester", roleDashboardTitle(UserRole.PIC))
        assertEquals("Maintenance Coordinator", roleDashboardTitle(UserRole.GESU))
        assertEquals("Technician", roleDashboardTitle(UserRole.PERSONNEL))
        assertEquals("Admin", roleDashboardTitle(UserRole.ADMIN))
    }

    @Test
    fun roleHomeScreen_returnsExpectedHomeRoute() {
        assertEquals(AppScreen.RequesterHome, roleHomeScreen(UserRole.PIC))
        assertEquals(AppScreen.CoordinatorHome, roleHomeScreen(UserRole.GESU))
        assertEquals(AppScreen.TechnicianHome, roleHomeScreen(UserRole.PERSONNEL))
        assertEquals(AppScreen.AdminHome, roleHomeScreen(UserRole.ADMIN))
    }

    @Test
    fun parentScreen_returnsRoleHomeForChildRoutes() {
        assertEquals(AppScreen.RequesterHome, parentScreen(AppScreen.RequesterNewRequest))
        assertEquals(AppScreen.RequesterHome, parentScreen(AppScreen.RequesterRequestDetail))
        assertEquals(AppScreen.CoordinatorHome, parentScreen(AppScreen.CoordinatorQueue))
        assertEquals(AppScreen.TechnicianHome, parentScreen(AppScreen.TechnicianTasks))
        assertEquals(AppScreen.AdminHome, parentScreen(AppScreen.AdminReports))
        assertEquals(null, parentScreen(AppScreen.AdminHome))
    }

    @Test
    fun defaultApiBaseUrl_pointsToLaravelApiV1() {
        assertTrue(DefaultApiBaseUrl.startsWith("http://"))
        assertTrue(DefaultApiBaseUrl.endsWith(":8000/api/v1"))
    }
}
