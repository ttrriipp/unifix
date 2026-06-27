package com.example.unifix.data.auth

import com.example.unifix.ui.app.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthResponseParserTest {
    @Test
    fun parseLoginResponse_readsLaravelTokenAndUserRole() {
        val json = """
            {
              "data": {
                "token": "1|plain-token",
                "user": {
                  "id": 7,
                  "name": "Office PIC",
                  "email": "pic@example.test",
                  "employee_id": "BPSU-PIC-001",
                  "username": "pic",
                  "role": "pic",
                  "office": "College of Engineering and Architecture",
                  "status": "active"
                }
              }
            }
        """.trimIndent()

        val result = parseLoginResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("1|plain-token", result.getOrThrow().token)
        assertEquals(UserRole.PIC, result.getOrThrow().user.role)
        assertEquals("Office PIC", result.getOrThrow().user.name)
        assertEquals("College of Engineering and Architecture", result.getOrThrow().user.office)
    }

    @Test
    fun parseLoginResponse_failsWhenRoleIsUnknown() {
        val json = """
            {
              "data": {
                "token": "1|plain-token",
                "user": {
                  "id": 7,
                  "name": "Unknown User",
                  "email": "unknown@example.test",
                  "employee_id": "BPSU-UNK-001",
                  "username": "unknown",
                  "role": "guest",
                  "office": "Main Campus",
                  "status": "active"
                }
              }
            }
        """.trimIndent()

        val result = parseLoginResponse(json)

        assertTrue(result.isFailure)
    }
}
