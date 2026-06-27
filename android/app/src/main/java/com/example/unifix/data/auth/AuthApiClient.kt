package com.example.unifix.data.auth

import com.example.unifix.ui.app.DefaultApiBaseUrl
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface AuthApiClient {
    suspend fun login(request: LoginRequest): Result<AuthSession>
}

class HttpAuthApiClient(
    private val baseUrl: String = DefaultApiBaseUrl,
) : AuthApiClient {
    override suspend fun login(request: LoginRequest): Result<AuthSession> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL("$baseUrl/auth/login").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    doOutput = true
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Content-Type", "application/json")
                }

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(request.toJson())
                }

                val responseBody = if (connection.responseCode in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    error(errorMessage(errorBody).ifBlank { "Unable to sign in." })
                }

                parseLoginResponse(responseBody).getOrThrow()
            }
        }
    }
}

private fun LoginRequest.toJson(): String {
    return """
        {
          "login": "${login.escapeJson()}",
          "password": "${password.escapeJson()}",
          "device_name": "${deviceName.escapeJson()}"
        }
    """.trimIndent()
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
