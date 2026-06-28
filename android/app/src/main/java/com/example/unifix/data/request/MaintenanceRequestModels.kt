package com.example.unifix.data.request

data class OfficeOption(
    val id: Long,
    val name: String,
    val building: String?,
)

data class CategoryOption(
    val id: Long,
    val name: String,
    val description: String?,
)

data class RequestMasterData(
    val offices: List<OfficeOption>,
    val categories: List<CategoryOption>,
)

data class MaintenanceRequestDraft(
    val officeId: Long? = null,
    val categoryId: Long? = null,
    val locationBuilding: String = "",
    val roomArea: String = "",
    val description: String = "",
    val urgencyLevel: String = "normal",
    val preferredSchedule: String = "",
    val contactPerson: String = "",
    val contactNumber: String = "",
    val photoPath: String = "",
    val additionalRemarks: String = "",
)

data class MaintenanceRequestSummary(
    val id: Long,
    val requestNumber: String,
    val officeId: Long,
    val categoryId: Long,
    val locationBuilding: String,
    val roomArea: String,
    val description: String,
    val urgencyLevel: String,
    val currentStatus: String,
    val contactPerson: String,
    val contactNumber: String,
)

data class GesuQueueItem(
    val id: Long,
    val requestNumber: String,
    val office: String?,
    val category: String?,
    val requestedBy: String?,
    val locationBuilding: String,
    val roomArea: String,
    val description: String,
    val urgencyLevel: String,
    val priorityLevel: String?,
    val currentStatus: String,
    val assessmentRemarks: String?,
    val assignedToId: Long?,
    val assignedToName: String?,
    val scheduledAt: String?,
    val createdAt: String?,
)

data class GesuAssessmentDraft(
    val priorityLevel: String = "normal",
    val assessmentRemarks: String = "",
)

data class PersonnelOption(
    val id: Long,
    val name: String,
    val office: String?,
    val contactNumber: String?,
)

data class GesuScheduleDraft(
    val assignedToUserId: Long? = null,
    val scheduledAt: String = "",
    val scheduleRemarks: String = "",
)

data class PersonnelTaskItem(
    val id: Long,
    val requestNumber: String,
    val office: String?,
    val category: String?,
    val locationBuilding: String,
    val roomArea: String,
    val description: String,
    val priorityLevel: String?,
    val currentStatus: String,
    val scheduledAt: String?,
    val completionDate: String?,
)

data class MaterialDraft(
    val materialName: String = "",
    val quantity: String = "",
    val unit: String = "",
    val remarks: String = "",
)

data class WorkUpdateDraft(
    val actionTaken: String = "",
    val remarks: String = "",
    val materials: List<MaterialDraft> = emptyList(),
)

fun MaintenanceRequestDraft.validationErrors(): List<String> {
    return buildList {
        if (officeId == null) add("Office is required.")
        if (categoryId == null) add("Category is required.")
        if (locationBuilding.isBlank()) add("Location/building is required.")
        if (roomArea.isBlank()) add("Room/area is required.")
        if (description.isBlank()) add("Problem description is required.")
        if (contactPerson.isBlank()) add("Contact person is required.")
        if (contactNumber.isBlank()) add("Contact number is required.")
    }
}

fun GesuAssessmentDraft.validationErrors(): List<String> {
    return buildList {
        if (assessmentRemarks.isBlank()) add("Assessment remarks are required.")
    }
}

fun GesuScheduleDraft.validationErrors(): List<String> {
    return buildList {
        if (assignedToUserId == null) add("Maintenance personnel is required.")
        if (scheduledAt.isBlank()) add("Schedule date/time is required.")
    }
}

fun GesuScheduleDraft.toJson(): String {
    val remarksLine = scheduleRemarks.trim().takeIf { it.isNotBlank() }?.let {
        """"schedule_remarks": "${it.escapeJson()}","""
    }.orEmpty()

    return """
        {
          "assigned_to_user_id": $assignedToUserId,
          "scheduled_at": "${scheduledAt.trim().escapeJson()}",
          $remarksLine
          "client": "android"
        }
    """.trimIndent()
}

fun WorkUpdateDraft.validationErrors(): List<String> {
    return buildList {
        if (actionTaken.isBlank()) add("Action taken is required.")
        materials.forEachIndexed { index, material ->
            if (material.materialName.isBlank()) add("Material ${index + 1} name is required.")
            if (material.quantity.toDoubleOrNull() == null) add("Material ${index + 1} quantity must be a number.")
            if (material.unit.isBlank()) add("Material ${index + 1} unit is required.")
        }
    }
}

fun WorkUpdateDraft.toJson(): String {
    val materialsJson = materials.joinToString(separator = ",") { material ->
        """
            {
              "material_name": "${material.materialName.trim().escapeJson()}",
              "quantity": ${material.quantity.trim()},
              "unit": "${material.unit.trim().escapeJson()}",
              "remarks": "${material.remarks.trim().escapeJson()}"
            }
        """.trimIndent()
    }

    return """
        {
          "action_taken": "${actionTaken.trim().escapeJson()}",
          "remarks": "${remarks.trim().escapeJson()}",
          "materials": [$materialsJson]
        }
    """.trimIndent()
}

fun MaintenanceRequestDraft.toJson(): String {
    val preferredScheduleLine = preferredSchedule.trim().takeIf { it.isNotBlank() }?.let {
        """"preferred_schedule": "${it.escapeJson()}","""
    }.orEmpty()
    val photoPathLine = photoPath.trim().takeIf { it.isNotBlank() }?.let {
        """"photo_path": "${it.escapeJson()}","""
    }.orEmpty()
    val remarksLine = additionalRemarks.trim().takeIf { it.isNotBlank() }?.let {
        """"additional_remarks": "${it.escapeJson()}","""
    }.orEmpty()

    return """
        {
          "office_id": $officeId,
          "category_id": $categoryId,
          "location_building": "${locationBuilding.trim().escapeJson()}",
          "room_area": "${roomArea.trim().escapeJson()}",
          "description": "${description.trim().escapeJson()}",
          "urgency_level": "${urgencyLevel.escapeJson()}",
          $preferredScheduleLine
          "contact_person": "${contactPerson.trim().escapeJson()}",
          "contact_number": "${contactNumber.trim().escapeJson()}",
          $photoPathLine
          $remarksLine
          "client": "android"
        }
    """.trimIndent()
}

fun parseMasterDataResponses(officesJson: String, categoriesJson: String): Result<RequestMasterData> = runCatching {
    RequestMasterData(
        offices = parseOfficeOptions(officesJson),
        categories = parseCategoryOptions(categoriesJson),
    )
}

fun parseSubmittedRequestResponse(json: String): Result<MaintenanceRequestSummary> = runCatching {
    MaintenanceRequestSummary(
        id = requiredJsonLong(json, "id"),
        requestNumber = requiredJsonString(json, "request_number"),
        officeId = requiredJsonLong(json, "office_id"),
        categoryId = requiredJsonLong(json, "category_id"),
        locationBuilding = requiredJsonString(json, "location_building"),
        roomArea = requiredJsonString(json, "room_area"),
        description = requiredJsonString(json, "description"),
        urgencyLevel = requiredJsonString(json, "urgency_level"),
        currentStatus = requiredJsonString(json, "current_status"),
        contactPerson = requiredJsonString(json, "contact_person"),
        contactNumber = requiredJsonString(json, "contact_number"),
    )
}

fun parseGesuQueueResponse(json: String): Result<List<GesuQueueItem>> = runCatching {
    jsonObjects(json).map { item ->
        parseGesuQueueItem(item)
    }
}

fun parseGesuRequestResponse(json: String): Result<GesuQueueItem> = runCatching {
    parseGesuQueueItem(json.substringAfter("\"data\""))
}

fun parsePersonnelOptionsResponse(json: String): Result<List<PersonnelOption>> = runCatching {
    jsonObjects(json).map { item ->
        PersonnelOption(
            id = requiredJsonLong(item, "id"),
            name = requiredJsonString(item, "name"),
            office = optionalJsonString(item, "office"),
            contactNumber = optionalJsonString(item, "contact_number"),
        )
    }
}

fun parsePersonnelTasksResponse(json: String): Result<List<PersonnelTaskItem>> = runCatching {
    jsonObjects(json).map { item ->
        parsePersonnelTaskItem(item)
    }
}

fun parsePersonnelTaskResponse(json: String): Result<PersonnelTaskItem> = runCatching {
    parsePersonnelTaskItem(json.substringAfter("\"data\""))
}

private fun parseOfficeOptions(json: String): List<OfficeOption> {
    return jsonObjects(json).map { item ->
        OfficeOption(
            id = requiredJsonLong(item, "id"),
            name = requiredJsonString(item, "name"),
            building = optionalJsonString(item, "building"),
        )
    }
}

private fun parseCategoryOptions(json: String): List<CategoryOption> {
    return jsonObjects(json).map { item ->
        CategoryOption(
            id = requiredJsonLong(item, "id"),
            name = requiredJsonString(item, "name"),
            description = optionalJsonString(item, "description"),
        )
    }
}

private fun parseGesuQueueItem(json: String): GesuQueueItem {
    return GesuQueueItem(
        id = requiredJsonLong(json, "id"),
        requestNumber = requiredJsonString(json, "request_number"),
        office = optionalJsonString(json, "office"),
        category = optionalJsonString(json, "category"),
        requestedBy = optionalJsonString(json, "requested_by"),
        locationBuilding = requiredJsonString(json, "location_building"),
        roomArea = requiredJsonString(json, "room_area"),
        description = requiredJsonString(json, "description"),
        urgencyLevel = requiredJsonString(json, "urgency_level"),
        priorityLevel = optionalJsonString(json, "priority_level"),
        currentStatus = requiredJsonString(json, "current_status"),
        assessmentRemarks = optionalJsonString(json, "assessment_remarks"),
        assignedToId = optionalJsonLong(json, "assigned_to_id"),
        assignedToName = optionalJsonString(json, "assigned_to_name"),
        scheduledAt = optionalJsonString(json, "scheduled_at"),
        createdAt = optionalJsonString(json, "created_at"),
    )
}

private fun parsePersonnelTaskItem(json: String): PersonnelTaskItem {
    return PersonnelTaskItem(
        id = requiredJsonLong(json, "id"),
        requestNumber = requiredJsonString(json, "request_number"),
        office = optionalJsonString(json, "office"),
        category = optionalJsonString(json, "category"),
        locationBuilding = requiredJsonString(json, "location_building"),
        roomArea = requiredJsonString(json, "room_area"),
        description = requiredJsonString(json, "description"),
        priorityLevel = optionalJsonString(json, "priority_level"),
        currentStatus = requiredJsonString(json, "current_status"),
        scheduledAt = optionalJsonString(json, "scheduled_at"),
        completionDate = optionalJsonString(json, "completion_date"),
    )
}

private fun jsonObjects(json: String): List<String> {
    return Regex("""\{[^{}]*\}""")
        .findAll(json.substringAfter("\"data\""))
        .map { it.value }
        .filter { it.contains("\"id\"") }
        .toList()
}

private fun requiredJsonString(json: String, key: String): String {
    return optionalJsonString(json, key) ?: error("Missing JSON string: $key")
}

private fun optionalJsonString(json: String, key: String): String? {
    val pattern = Regex(""""$key"\s*:\s*(?:"((?:\\.|[^"\\])*)"|null)""")
    val match = pattern.find(json) ?: return null
    val value = match.groupValues.getOrNull(1).orEmpty()

    return value.ifEmpty { null }?.replace("\\/", "/")?.replace("\\\"", "\"")
}

private fun requiredJsonLong(json: String, key: String): Long {
    return optionalJsonLong(json, key) ?: error("Missing JSON number: $key")
}

private fun optionalJsonLong(json: String, key: String): Long? {
    val pattern = Regex(""""$key"\s*:\s*(\d+)""")
    return pattern.find(json)?.groupValues?.get(1)?.toLong()
}

private fun String.escapeJson(): String {
    return replace("\\", "\\\\").replace("\"", "\\\"")
}
