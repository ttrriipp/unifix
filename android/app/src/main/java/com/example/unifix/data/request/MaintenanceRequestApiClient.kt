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
}

class HttpMaintenanceRequestApiClient(
    private val baseUrl: String = DefaultApiBaseUrl,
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
                val connection = openConnection("$baseUrl/requests", token).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(draft.toJson())
                }

                parseSubmittedRequestResponse(readJson(connection, "Unable to submit request.")).getOrThrow()
            }
        }
    }

    private fun getJson(url: String, token: String): String {
        val connection = openConnection(url, token).apply {
            requestMethod = "GET"
        }

        return readJson(connection, "Unable to load request data.")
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
}
