package com.example.unifix.data.request

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    @Test
    fun parsePersonnelOptionsResponse_readsActivePersonnelOptions() {
        val json = """
            {
              "data": [
                {
                  "id": 7,
                  "name": "Maintenance Personnel",
                  "office": "General Services Unit",
                  "contact_number": "09175556666"
                }
              ]
            }
        """.trimIndent()

        val result = parsePersonnelOptionsResponse(json)

        assertTrue(result.isSuccess)
        assertEquals(7L, result.getOrThrow().single().id)
        assertEquals("Maintenance Personnel", result.getOrThrow().single().name)
    }

    @Test
    fun gesuScheduleDraftValidation_requiresPersonnelAndSchedule() {
        val draft = GesuScheduleDraft()

        assertEquals(
            listOf("Maintenance personnel is required.", "Schedule date/time is required."),
            draft.validationErrors(),
        )
    }

    @Test
    fun parseGesuRequestResponse_readsScheduleAndAssignmentFields() {
        val json = """
            {
              "data": {
                "id": 12,
                "request_number": "MR-2026-0002",
                "office": "College of Engineering and Architecture",
                "category": "Electrical",
                "requested_by": "Office PIC",
                "location_building": "CEA Building",
                "room_area": "Room 201",
                "description": "Light fixture is flickering.",
                "urgency_level": "normal",
                "priority_level": "high",
                "current_status": "scheduled",
                "assessment_remarks": "Ready for schedule.",
                "assigned_to_id": 7,
                "assigned_to_name": "Maintenance Personnel",
                "scheduled_at": "2026-06-28T09:30:00.000000Z",
                "created_at": "2026-06-27T08:00:00.000000Z"
              }
            }
        """.trimIndent()

        val result = parseGesuRequestResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("scheduled", result.getOrThrow().currentStatus)
        assertEquals(7L, result.getOrThrow().assignedToId)
        assertEquals("Maintenance Personnel", result.getOrThrow().assignedToName)
    }

    @Test
    fun parsePersonnelTasksResponse_readsAssignedTasks() {
        val json = """
            {
              "data": [
                {
                  "id": 33,
                  "request_number": "MR-2026-SCHED-002",
                  "office": "General Services Unit",
                  "category": "Building / Classroom / Structural",
                  "location_building": "Administration Building",
                  "room_area": "Lobby",
                  "description": "Door hinge needs replacement.",
                  "priority_level": "high",
                  "current_status": "scheduled",
                  "scheduled_at": "2026-06-28T09:30:00.000000Z"
                }
              ]
            }
        """.trimIndent()

        val result = parsePersonnelTasksResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("MR-2026-SCHED-002", result.getOrThrow().single().requestNumber)
        assertEquals("scheduled", result.getOrThrow().single().currentStatus)
    }

    @Test
    fun workUpdateDraftValidation_requiresActionTaken() {
        val draft = WorkUpdateDraft()

        assertEquals(listOf("Action taken is required."), draft.validationErrors())
    }

    @Test
    fun workUpdateDraftJson_includesMaterials() {
        val draft = WorkUpdateDraft(
            actionTaken = "Replaced damaged hinge.",
            remarks = "Door now closes properly.",
            materials = listOf(
                MaterialDraft(
                    materialName = "Door hinge",
                    quantity = "2",
                    unit = "pcs",
                    remarks = "Heavy duty",
                ),
            ),
        )

        val json = draft.toJson()

        assertTrue(json.contains(""""action_taken": "Replaced damaged hinge.""""))
        assertTrue(json.contains(""""material_name": "Door hinge""""))
        assertTrue(json.contains(""""quantity": 2"""))
    }

    @Test
    fun parsePersonnelTaskResponse_readsCompletedTask() {
        val json = """
            {
              "data": {
                "id": 33,
                "request_number": "MR-2026-SCHED-002",
                "office": "General Services Unit",
                "category": "Building / Classroom / Structural",
                "location_building": "Administration Building",
                "room_area": "Lobby",
                "description": "Door hinge needs replacement.",
                "priority_level": "high",
                "current_status": "completed",
                "scheduled_at": "2026-06-28T09:30:00.000000Z",
                "completion_date": "2026-06-28T11:30:00.000000Z"
              }
            }
        """.trimIndent()

        val result = parsePersonnelTaskResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("completed", result.getOrThrow().currentStatus)
        assertEquals("2026-06-28T11:30:00.000000Z", result.getOrThrow().completionDate)
    }

    @Test
    fun feedbackDraftValidation_requiresRatingForConfirmation() {
        val draft = FeedbackDraft(isSatisfactory = true)

        assertEquals(listOf("Rating is required."), draft.validationErrors())
    }

    @Test
    fun feedbackDraftValidation_requiresRemarksForReopen() {
        val draft = FeedbackDraft(isSatisfactory = false, rating = 2)

        assertEquals(listOf("Remarks are required when reopening work."), draft.validationErrors())
    }

    @Test
    fun feedbackDraftJson_includesConfirmationFields() {
        val draft = FeedbackDraft(isSatisfactory = true, rating = 5, remarks = "Resolved quickly.")

        val json = draft.toJson()

        assertTrue(json.contains(""""rating": 5"""))
        assertTrue(json.contains(""""remarks": "Resolved quickly.""""))
    }

    @Test
    fun parsePicRequestsResponse_readsCompletedRequests() {
        val json = """
            {
              "data": [
                {
                  "id": 41,
                  "request_number": "MR-2026-PIC-001",
                  "office_id": 2,
                  "category_id": 5,
                  "location_building": "CEA Building",
                  "room_area": "Room 201",
                  "description": "Light fixture is flickering.",
                  "urgency_level": "normal",
                  "current_status": "completed",
                  "contact_person": "Office PIC",
                  "contact_number": "09170000001",
                  "completion_date": "2026-06-28T11:00:00.000000Z"
                }
              ]
            }
        """.trimIndent()

        val result = parsePicRequestsResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("completed", result.getOrThrow().single().currentStatus)
        assertEquals("2026-06-28T11:00:00.000000Z", result.getOrThrow().single().completionDate)
    }

    @Test
    fun parseReportResponse_readsActionMaterialsAndFeedback() {
        val json = """
            {
              "data": [
                {
                  "id": 41,
                  "request_number": "MR-2026-REPORT-010",
                  "office": "College of Engineering and Architecture",
                  "category": "Electrical",
                  "assigned_to": "Maintenance Personnel",
                  "location_building": "CEA Building",
                  "room_area": "Room 201",
                  "description": "Light fixture is flickering.",
                  "status": "confirmed",
                  "priority": "emergency",
                  "created_at": "2026-06-10T08:00:00.000000Z",
                  "scheduled_at": "2026-06-10T09:00:00.000000Z",
                  "completion_date": "2026-06-10T11:00:00.000000Z",
                  "action_taken": "Replaced light fixture.",
                  "materials": [
                    {"material_name": "LED tube", "quantity": 1, "unit": "pc", "remarks": null}
                  ],
                  "feedback": {"is_satisfactory": true, "rating": 5, "remarks": "Working well."}
                }
              ]
            }
        """.trimIndent()

        val result = parseReportResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("MR-2026-REPORT-010", result.getOrThrow().single().requestNumber)
        assertEquals("LED tube", result.getOrThrow().single().materials.single().materialName)
        assertEquals(5, result.getOrThrow().single().feedback?.rating)
    }

    @Test
    fun parseReportResponse_allowsRowsWithoutFeedback() {
        val json = """
            {
              "data": [
                {
                  "id": 42,
                  "request_number": "MR-2026-REPORT-011",
                  "office": "College of Engineering and Architecture",
                  "category": "Electrical",
                  "assigned_to": null,
                  "location_building": "CEA Building",
                  "room_area": "Room 201",
                  "description": "Light fixture is flickering.",
                  "status": "submitted",
                  "priority": null,
                  "created_at": "2026-06-10T08:00:00.000000Z",
                  "scheduled_at": null,
                  "completion_date": null,
                  "action_taken": null,
                  "materials": [],
                  "feedback": null
                }
              ]
            }
        """.trimIndent()

        val result = parseReportResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("MR-2026-REPORT-011", result.getOrThrow().single().requestNumber)
        assertNull(result.getOrThrow().single().feedback)
    }

    @Test
    fun parseReportResponse_allowsRowsWithMissingFeedbackField() {
        val json = """
            {
              "data": [
                {
                  "id": 43,
                  "request_number": "MR-2026-REPORT-012",
                  "office": "College of Engineering and Architecture",
                  "category": "Electrical",
                  "assigned_to": null,
                  "location_building": "CEA Building",
                  "room_area": "Room 201",
                  "description": "Light fixture is flickering.",
                  "status": "submitted",
                  "priority": null,
                  "created_at": "2026-06-10T08:00:00.000000Z",
                  "scheduled_at": null,
                  "completion_date": null,
                  "action_taken": null,
                  "materials": []
                }
              ]
            }
        """.trimIndent()

        val result = parseReportResponse(json)

        assertTrue(result.isSuccess)
        assertEquals("MR-2026-REPORT-012", result.getOrThrow().single().requestNumber)
        assertNull(result.getOrThrow().single().feedback)
    }
}
