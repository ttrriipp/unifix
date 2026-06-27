package com.example.unifix.data.request

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MaintenanceRequestParserTest {
    @Test
    fun parseMasterDataResponse_readsOfficesAndCategories() {
        val officesJson = """
            {
              "data": [
                {"id": 1, "name": "General Services Unit", "building": "Administration Building", "status": "active"},
                {"id": 2, "name": "College of Engineering and Architecture", "building": "CEA Building", "status": "active"}
              ]
            }
        """.trimIndent()
        val categoriesJson = """
            {
              "data": [
                {"id": 5, "name": "Electrical", "description": null, "status": "active"}
              ]
            }
        """.trimIndent()

        val result = parseMasterDataResponses(officesJson, categoriesJson)

        assertTrue(result.isSuccess)
        assertEquals("College of Engineering and Architecture", result.getOrThrow().offices[1].name)
        assertEquals("Electrical", result.getOrThrow().categories.single().name)
    }

    @Test
    fun parseSubmittedRequestResponse_readsTrackingFields() {
        val json = """
            {
              "data": {
                "id": 11,
                "request_number": "MR-2026-0001",
                "office_id": 2,
                "category_id": 5,
                "location_building": "CEA Building",
                "room_area": "Room 201",
                "description": "Light fixture is flickering.",
                "urgency_level": "normal",
                "current_status": "submitted",
                "contact_person": "Office PIC",
                "contact_number": "09170000001"
              }
            }
        """.trimIndent()

        val result = parseSubmittedRequestResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("MR-2026-0001", result.getOrThrow().requestNumber)
        assertEquals("submitted", result.getOrThrow().currentStatus)
        assertEquals("Office PIC", result.getOrThrow().contactPerson)
    }

    @Test
    fun maintenanceRequestDraftValidation_requiresCoreFields() {
        val draft = MaintenanceRequestDraft()

        val errors = draft.validationErrors()

        assertEquals(
            listOf(
                "Office is required.",
                "Category is required.",
                "Location/building is required.",
                "Room/area is required.",
                "Problem description is required.",
                "Contact person is required.",
                "Contact number is required.",
            ),
            errors,
        )
    }

    @Test
    fun parseGesuQueueResponse_readsQueueItems() {
        val json = """
            {
              "data": [
                {
                  "id": 12,
                  "request_number": "MR-2026-0002",
                  "office": "College of Engineering and Architecture",
                  "category": "Electrical",
                  "requested_by": "Office PIC",
                  "location_building": "CEA Building",
                  "room_area": "Room 201",
                  "description": "Light fixture is flickering.",
                  "urgency_level": "normal",
                  "priority_level": "emergency",
                  "current_status": "assessed",
                  "assessment_remarks": "Safety risk near the panel.",
                  "created_at": "2026-06-27T08:00:00.000000Z"
                }
              ]
            }
        """.trimIndent()

        val result = parseGesuQueueResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("MR-2026-0002", result.getOrThrow().single().requestNumber)
        assertEquals("emergency", result.getOrThrow().single().priorityLevel)
        assertEquals("Safety risk near the panel.", result.getOrThrow().single().assessmentRemarks)
    }

    @Test
    fun gesuAssessmentDraftValidation_requiresRemarks() {
        val draft = GesuAssessmentDraft(priorityLevel = "high")

        assertEquals(listOf("Assessment remarks are required."), draft.validationErrors())
    }
}
