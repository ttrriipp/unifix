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

private fun jsonObjects(json: String): List<String> {
    return Regex("""\{[^{}]*}""")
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
    val pattern = Regex(""""$key"\s*:\s*(\d+)""")
    return pattern.find(json)?.groupValues?.get(1)?.toLong() ?: error("Missing JSON number: $key")
}

private fun String.escapeJson(): String {
    return replace("\\", "\\\\").replace("\"", "\\\"")
}
