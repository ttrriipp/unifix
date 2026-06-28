package com.example.unifix.data.request

import com.example.unifix.ui.app.DefaultApiBaseUrl
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface MaintenanceRequestApiClient {
    suspend fun loadMasterData(token: String): Result<RequestMasterData>
    suspend fun submitRequest(token: String, draft: MaintenanceRequestDraft): Result<MaintenanceRequestSummary>
    suspend fun loadPicRequests(token: String): Result<List<MaintenanceRequestSummary>>
    suspend fun confirmRequest(token: String, requestId: Long, draft: FeedbackDraft): Result<FeedbackResult>
    suspend fun reopenRequest(token: String, requestId: Long, draft: FeedbackDraft): Result<FeedbackResult>
    suspend fun loadGesuQueue(token: String): Result<List<GesuQueueItem>>
    suspend fun loadPersonnelOptions(token: String, officeId: Long? = null): Result<List<PersonnelOption>>
    suspend fun receiveRequest(token: String, requestId: Long): Result<GesuQueueItem>
    suspend fun assessRequest(token: String, requestId: Long, draft: GesuAssessmentDraft): Result<GesuQueueItem>
    suspend fun scheduleRequest(token: String, requestId: Long, draft: GesuScheduleDraft): Result<GesuQueueItem>
    suspend fun loadPersonnelTasks(token: String): Result<List<PersonnelTaskItem>>
    suspend fun startPersonnelTask(token: String, requestId: Long, remarks: String): Result<PersonnelTaskItem>
    suspend fun submitWorkUpdate(token: String, requestId: Long, draft: WorkUpdateDraft): Result<WorkUpdateDraft>
    suspend fun completePersonnelTask(token: String, requestId: Long, remarks: String): Result<PersonnelTaskItem>
    suspend fun loadReports(token: String, filters: ReportFilters): Result<List<ReportItem>>
}

class HttpMaintenanceRequestApiClient(
    private val baseUrl: String = DefaultApiBaseUrl,
    private val appContext: android.content.Context? = null,
) : MaintenanceRequestApiClient {
    override suspend fun loadMasterData(token: String): Result<RequestMasterData> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val officesJson = getJson("$baseUrl/offices", token)
                val categoriesJson = getJson("$baseUrl/categories", token)

                parseMasterDataResponses(officesJson, categoriesJson).getOrThrow()
            }
        }
    }

    override suspend fun submitRequest(
        token: String,
        draft: MaintenanceRequestDraft,
    ): Result<MaintenanceRequestSummary> {
        return withContext(Dispatchers.IO) {
            runCatching {
                if (draft.photoPath.isNotBlank() && draft.photoPath.startsWith("content://")) {
                    // Multipart upload with photo
                    submitRequestMultipart(token, draft)
                } else {
                    // JSON submission without photo
                    submitRequestJson(token, draft)
                }
            }
        }
    }

    private fun submitRequestJson(token: String, draft: MaintenanceRequestDraft): MaintenanceRequestSummary {
        val connection = openConnection("$baseUrl/requests", token).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
        }

        OutputStreamWriter(connection.outputStream).use { writer ->
            writer.write(draft.toJsonWithoutPhoto())
        }

        return parseSubmittedRequestResponse(readJson(connection, "Unable to submit request.")).getOrThrow()
    }

    private fun submitRequestMultipart(token: String, draft: MaintenanceRequestDraft): MaintenanceRequestSummary {
        val boundary = "----BpsuBoundary${System.currentTimeMillis()}"
        val connection = openConnection("$baseUrl/requests", token).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }

        val outputStream = connection.outputStream

        // Text fields
        val fields = mapOf(
            "office_id" to draft.officeId?.toString().orEmpty(),
            "category_id" to draft.categoryId?.toString().orEmpty(),
            "location_building" to draft.locationBuilding,
            "room_area" to draft.roomArea,
            "description" to draft.description,
            "urgency_level" to draft.urgencyLevel,
            "preferred_schedule" to draft.preferredSchedule,
            "contact_person" to draft.contactPerson,
            "contact_number" to draft.contactNumber,
            "additional_remarks" to draft.additionalRemarks,
        )
        for ((key, value) in fields) {
            if (value.isNotBlank()) {
                outputStream.write("--$boundary\r\n".toByteArray())
                outputStream.write("Content-Disposition: form-data; name=\"$key\"\r\n\r\n".toByteArray())
                outputStream.write("$value\r\n".toByteArray())
            }
        }

        // Photo file
        val context = appContext
        if (context != null) {
            val uri = android.net.Uri.parse(draft.photoPath)
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            val extension = when {
                mimeType.contains("png") -> "png"
                mimeType.contains("gif") -> "gif"
                mimeType.contains("webp") -> "webp"
                else -> "jpg"
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                outputStream.write("--$boundary\r\n".toByteArray())
                outputStream.write("Content-Disposition: form-data; name=\"photo_path\"; filename=\"photo.$extension\"\r\n".toByteArray())
                outputStream.write("Content-Type: $mimeType\r\n\r\n".toByteArray())
                input.copyTo(outputStream)
                outputStream.write("\r\n".toByteArray())
            }
        }

        outputStream.write("--$boundary--\r\n".toByteArray())
        outputStream.flush()
        outputStream.close()

        return parseSubmittedRequestResponse(readJson(connection, "Unable to submit request.")).getOrThrow()
    }

    override suspend fun loadPicRequests(token: String): Result<List<MaintenanceRequestSummary>> {
        return withContext(Dispatchers.IO) {
            runCatching {
                parsePicRequestsResponse(getJson("$baseUrl/requests", token)).getOrThrow()
            }
        }
    }

    override suspend fun confirmRequest(
        token: String,
        requestId: Long,
        draft: FeedbackDraft,
    ): Result<FeedbackResult> {
        return submitFeedback(
            token = token,
            url = "$baseUrl/pic/requests/$requestId/confirm",
            draft = draft,
            fallbackMessage = "Unable to confirm completed work.",
        )
    }

    override suspend fun reopenRequest(
        token: String,
        requestId: Long,
        draft: FeedbackDraft,
    ): Result<FeedbackResult> {
        return submitFeedback(
            token = token,
            url = "$baseUrl/pic/requests/$requestId/reopen",
            draft = draft,
            fallbackMessage = "Unable to reopen completed work.",
        )
    }

    override suspend fun loadGesuQueue(token: String): Result<List<GesuQueueItem>> {
        return withContext(Dispatchers.IO) {
            runCatching {
                parseGesuQueueResponse(getJson("$baseUrl/gesu/requests/queue", token)).getOrThrow()
            }
        }
    }

    override suspend fun loadPersonnelOptions(token: String, officeId: Long?): Result<List<PersonnelOption>> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = if (officeId != null) {
                    "$baseUrl/gesu/personnel?office_id=$officeId"
                } else {
                    "$baseUrl/gesu/personnel"
                }
                parsePersonnelOptionsResponse(getJson(url, token)).getOrThrow()
            }
        }
    }

    override suspend fun receiveRequest(token: String, requestId: Long): Result<GesuQueueItem> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val json = patchJson(
                    url = "$baseUrl/gesu/requests/$requestId/receive",
                    token = token,
                    body = """{"remarks":"Request acknowledged from Android."}""",
                    fallbackMessage = "Unable to receive request.",
                )

                parseGesuRequestResponse(json).getOrThrow()
            }
        }
    }

    override suspend fun assessRequest(
        token: String,
        requestId: Long,
        draft: GesuAssessmentDraft,
    ): Result<GesuQueueItem> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val json = patchJson(
                    url = "$baseUrl/gesu/requests/$requestId/assessment",
                    token = token,
                    body = """
                        {
                          "priority_level": "${draft.priorityLevel}",
                          "assessment_remarks": "${draft.assessmentRemarks.escapeJson()}"
                        }
                    """.trimIndent(),
                    fallbackMessage = "Unable to assess request.",
                )

                parseGesuRequestResponse(json).getOrThrow()
            }
        }
    }

    override suspend fun scheduleRequest(
        token: String,
        requestId: Long,
        draft: GesuScheduleDraft,
    ): Result<GesuQueueItem> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val json = patchJson(
                    url = "$baseUrl/gesu/requests/$requestId/schedule",
                    token = token,
                    body = draft.toJson(),
                    fallbackMessage = "Unable to schedule request.",
                )

                parseGesuRequestResponse(json).getOrThrow()
            }
        }
    }

    override suspend fun loadPersonnelTasks(token: String): Result<List<PersonnelTaskItem>> {
        return withContext(Dispatchers.IO) {
            runCatching {
                parsePersonnelTasksResponse(getJson("$baseUrl/personnel/tasks", token)).getOrThrow()
            }
        }
    }

    override suspend fun startPersonnelTask(token: String, requestId: Long, remarks: String): Result<PersonnelTaskItem> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val body = """{"remarks":"${remarks.escapeJson()}"}"""
                val json = patchJson(
                    url = "$baseUrl/personnel/tasks/$requestId/start",
                    token = token,
                    body = body,
                    fallbackMessage = "Unable to start task.",
                )

                parsePersonnelTaskResponse(json).getOrThrow()
            }
        }
    }

    override suspend fun submitWorkUpdate(
        token: String,
        requestId: Long,
        draft: WorkUpdateDraft,
    ): Result<WorkUpdateDraft> {
        return withContext(Dispatchers.IO) {
            runCatching {
                postJson(
                    url = "$baseUrl/personnel/tasks/$requestId/work-updates",
                    token = token,
                    body = draft.toJson(),
                    fallbackMessage = "Unable to record work update.",
                )

                draft
            }
        }
    }

    override suspend fun completePersonnelTask(
        token: String,
        requestId: Long,
        remarks: String,
    ): Result<PersonnelTaskItem> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val body = """{"remarks":"${remarks.escapeJson()}"}"""
                val json = patchJson(
                    url = "$baseUrl/personnel/tasks/$requestId/complete",
                    token = token,
                    body = body,
                    fallbackMessage = "Unable to complete task.",
                )

                parsePersonnelTaskResponse(json).getOrThrow()
            }
        }
    }

    override suspend fun loadReports(token: String, filters: ReportFilters): Result<List<ReportItem>> {
        return withContext(Dispatchers.IO) {
            runCatching {
                parseReportResponse(getJson("$baseUrl/reports/requests${filters.toQueryString()}", token)).getOrThrow()
            }
        }
    }

    private suspend fun submitFeedback(
        token: String,
        url: String,
        draft: FeedbackDraft,
        fallbackMessage: String,
    ): Result<FeedbackResult> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val json = postJson(
                    url = url,
                    token = token,
                    body = draft.toJson(),
                    fallbackMessage = fallbackMessage,
                )

                parseFeedbackResponse(json).getOrThrow()
            }
        }
    }

    private fun getJson(url: String, token: String): String {
        val connection = openConnection(url, token).apply {
            requestMethod = "GET"
        }

        return readJson(connection, "Unable to load request data.")
    }

    private fun patchJson(url: String, token: String, body: String, fallbackMessage: String): String {
        val connection = openConnection(url, token).apply {
            requestMethod = "PATCH"
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
        }

        OutputStreamWriter(connection.outputStream).use { writer ->
            writer.write(body)
        }

        return readJson(connection, fallbackMessage)
    }

    private fun postJson(url: String, token: String, body: String, fallbackMessage: String): String {
        val connection = openConnection(url, token).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
        }

        OutputStreamWriter(connection.outputStream).use { writer ->
            writer.write(body)
        }

        return readJson(connection, fallbackMessage)
    }

    private fun openConnection(url: String, token: String): HttpURLConnection {
        return (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $token")
        }
    }

    private fun readJson(connection: HttpURLConnection, fallbackMessage: String): String {
        return if (connection.responseCode in 200..299) {
            connection.inputStream.bufferedReader().use { it.readText() }
        } else {
            val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            error(errorMessage(errorBody).ifBlank { fallbackMessage })
        }
    }

    private fun errorMessage(json: String): String {
        return Regex(""""message"\s*:\s*"((?:\\.|[^"\\])*)"""")
            .find(json)
            ?.groupValues
            ?.get(1)
            ?.replace("\\\"", "\"")
            .orEmpty()
    }

    private fun String.escapeJson(): String {
        return replace("\\", "\\\\").replace("\"", "\\\"")
    }
}
