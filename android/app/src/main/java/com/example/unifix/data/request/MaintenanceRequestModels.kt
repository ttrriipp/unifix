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
    val office: String? = null,
    val category: String? = null,
    val locationBuilding: String,
    val roomArea: String,
    val description: String,
    val urgencyLevel: String,
    val currentStatus: String,
    val contactPerson: String,
    val contactNumber: String,
    val photoPath: String? = null,
    val completionDate: String? = null,
)

data class GesuQueueItem(
    val id: Long,
    val requestNumber: String,
    val officeId: Long? = null,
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
    val photoPath: String? = null,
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
    val specialization: String? = null,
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
    val photoPath: String? = null,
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

data class FeedbackDraft(
    val isSatisfactory: Boolean,
    val rating: Int? = null,
    val remarks: String = "",
)

data class FeedbackResult(
    val requestId: Long,
    val requestNumber: String,
    val currentStatus: String,
    val isSatisfactory: Boolean,
    val rating: Int?,
    val remarks: String?,
)

data class ReportFilters(
    val dateFrom: String = "",
    val dateTo: String = "",
    val officeId: String = "",
    val categoryId: String = "",
    val status: String = "",
    val priority: String = "",
    val personnelId: String = "",
)

data class ReportMaterial(
    val materialName: String,
    val quantity: Double,
    val unit: String,
    val remarks: String?,
)

data class ReportFeedback(
    val isSatisfactory: Boolean,
    val rating: Int?,
    val remarks: String?,
)

data class ReportItem(
    val id: Long,
    val requestNumber: String,
    val office: String?,
    val category: String?,
    val assignedTo: String?,
    val locationBuilding: String,
    val roomArea: String,
    val description: String,
    val status: String,
    val priority: String?,
    val createdAt: String?,
    val scheduledAt: String?,
    val completionDate: String?,
    val actionTaken: String,
    val materials: List<ReportMaterial>,
    val feedback: ReportFeedback?,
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

fun FeedbackDraft.validationErrors(): List<String> {
    return buildList {
        if (rating == null) add("Rating is required.")
        if (rating != null && rating !in 1..5) add("Rating must be from 1 to 5.")
        if (!isSatisfactory && remarks.isBlank()) add("Remarks are required when reopening work.")
    }
}

fun FeedbackDraft.toJson(): String {
    val ratingValue = rating ?: 0

    return """
        {
          "rating": $ratingValue,
          "remarks": "${remarks.trim().escapeJson()}"
        }
    """.trimIndent()
}

fun ReportFilters.toQueryString(): String {
    val values = listOf(
        "date_from" to dateFrom,
        "date_to" to dateTo,
        "office_id" to officeId,
        "category_id" to categoryId,
        "status" to status,
        "priority" to priority,
        "personnel_id" to personnelId,
    ).mapNotNull { (key, value) ->
        value.trim().takeIf { it.isNotBlank() }?.let { "$key=${it.urlEncode()}" }
    }

    return values.takeIf { it.isNotEmpty() }?.joinToString(prefix = "?", separator = "&").orEmpty()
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

fun MaintenanceRequestDraft.toJsonWithoutPhoto(): String {
    val preferredScheduleLine = preferredSchedule.trim().takeIf { it.isNotBlank() }?.let {
        """"preferred_schedule": "${it.escapeJson()}","""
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
    parsePicRequestItem(json.substringAfter("\"data\""))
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
            specialization = optionalJsonString(item, "specialization"),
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

fun parsePicRequestsResponse(json: String): Result<List<MaintenanceRequestSummary>> = runCatching {
    jsonObjects(json).map { item -> parsePicRequestItem(item) }
}

fun parseFeedbackResponse(json: String): Result<FeedbackResult> = runCatching {
    val data = json.substringAfter("\"data\"")
    val feedback = data.substringAfter("\"feedback\"")

    FeedbackResult(
        requestId = requiredJsonLong(data, "id"),
        requestNumber = requiredJsonString(data, "request_number"),
        currentStatus = requiredJsonString(data, "current_status"),
        isSatisfactory = requiredJsonBoolean(feedback, "is_satisfactory"),
        rating = optionalJsonInt(feedback, "rating"),
        remarks = optionalJsonString(feedback, "remarks"),
    )
}

fun parseReportResponse(json: String): Result<List<ReportItem>> = runCatching {
    jsonObjects(json).map { item -> parseReportItem(item) }
}

private fun parsePicRequestItem(json: String): MaintenanceRequestSummary {
    return MaintenanceRequestSummary(
        id = requiredJsonLong(json, "id"),
        requestNumber = requiredJsonString(json, "request_number"),
        officeId = optionalJsonLong(json, "office_id") ?: 0,
        categoryId = optionalJsonLong(json, "category_id") ?: 0,
        office = optionalJsonString(json, "office"),
        category = optionalJsonString(json, "category"),
        locationBuilding = requiredJsonString(json, "location_building"),
        roomArea = requiredJsonString(json, "room_area"),
        description = requiredJsonString(json, "description"),
        urgencyLevel = requiredJsonString(json, "urgency_level"),
        currentStatus = requiredJsonString(json, "current_status"),
        contactPerson = requiredJsonString(json, "contact_person"),
        contactNumber = requiredJsonString(json, "contact_number"),
        photoPath = optionalJsonString(json, "photo_path"),
        completionDate = optionalJsonString(json, "completion_date"),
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

private fun parseGesuQueueItem(json: String): GesuQueueItem {
    return GesuQueueItem(
        id = requiredJsonLong(json, "id"),
        requestNumber = requiredJsonString(json, "request_number"),
        officeId = optionalJsonLong(json, "office_id"),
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
        photoPath = optionalJsonString(json, "photo_path"),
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
        photoPath = optionalJsonString(json, "photo_path"),
    )
}

private fun parseReportItem(json: String): ReportItem {
    val materialsJson = json.substringAfter("\"materials\"", "")
    val feedbackJson = json.substringAfter("\"feedback\"", "")

    return ReportItem(
        id = requiredJsonLong(json, "id"),
        requestNumber = requiredJsonString(json, "request_number"),
        office = optionalJsonString(json, "office"),
        category = optionalJsonString(json, "category"),
        assignedTo = optionalJsonString(json, "assigned_to"),
        locationBuilding = requiredJsonString(json, "location_building"),
        roomArea = requiredJsonString(json, "room_area"),
        description = requiredJsonString(json, "description"),
        status = requiredJsonString(json, "status"),
        priority = optionalJsonString(json, "priority"),
        createdAt = optionalJsonString(json, "created_at"),
        scheduledAt = optionalJsonString(json, "scheduled_at"),
        completionDate = optionalJsonString(json, "completion_date"),
        actionTaken = optionalJsonString(json, "action_taken").orEmpty(),
        materials = jsonObjects(materialsJson).map { material ->
            ReportMaterial(
                materialName = requiredJsonString(material, "material_name"),
                quantity = optionalJsonDouble(material, "quantity") ?: 0.0,
                unit = requiredJsonString(material, "unit"),
                remarks = optionalJsonString(material, "remarks"),
            )
        },
        feedback = parseOptionalReportFeedback(feedbackJson),
    )
}

private fun parseOptionalReportFeedback(json: String): ReportFeedback? {
    val trimmed = json.trimStart()

    if (trimmed.isBlank() || trimmed.startsWith(": null") || !trimmed.contains(""""is_satisfactory"""")) {
        return null
    }

    return ReportFeedback(
        isSatisfactory = requiredJsonBoolean(json, "is_satisfactory"),
        rating = optionalJsonInt(json, "rating"),
        remarks = optionalJsonString(json, "remarks"),
    )
}

private fun jsonObjects(json: String): List<String> {
    val source = json.substringAfter("\"data\"", json)
    val objects = mutableListOf<String>()
    var depth = 0
    var start = -1
    var inString = false
    var isEscaped = false

    source.forEachIndexed { index, char ->
        if (isEscaped) {
            isEscaped = false
            return@forEachIndexed
        }
        if (char == '\\' && inString) {
            isEscaped = true
            return@forEachIndexed
        }
        if (char == '"') {
            inString = !inString
            return@forEachIndexed
        }
        if (inString) return@forEachIndexed

        when (char) {
            '{' -> {
                if (depth == 0) start = index
                depth += 1
            }
            '}' -> {
                depth -= 1
                if (depth == 0 && start >= 0) {
                    objects.add(source.substring(start, index + 1))
                    start = -1
                }
            }
        }
    }

    return objects.filter { it.contains("\"id\"") || it.contains("\"material_name\"") }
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

private fun optionalJsonInt(json: String, key: String): Int? {
    val pattern = Regex(""""$key"\s*:\s*(\d+)""")
    return pattern.find(json)?.groupValues?.get(1)?.toInt()
}

private fun optionalJsonDouble(json: String, key: String): Double? {
    val pattern = Regex(""""$key"\s*:\s*(\d+(?:\.\d+)?)""")
    return pattern.find(json)?.groupValues?.get(1)?.toDouble()
}

private fun requiredJsonBoolean(json: String, key: String): Boolean {
    val pattern = Regex(""""$key"\s*:\s*(true|false)""")
    return pattern.find(json)?.groupValues?.get(1)?.toBooleanStrict()
        ?: error("Missing JSON boolean: $key")
}

private fun String.escapeJson(): String {
    return replace("\\", "\\\\").replace("\"", "\\\"")
}

private fun String.urlEncode(): String {
    return java.net.URLEncoder.encode(this, Charsets.UTF_8.name())
}
