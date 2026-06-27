package com.example.unifix.data.auth

import com.example.unifix.ui.app.UserRole

data class LoginRequest(
    val login: String,
    val password: String,
    val deviceName: String = "android-app",
)

data class AuthSession(
    val token: String,
    val user: AuthUser,
)

data class AuthUser(
    val id: Long,
    val name: String,
    val email: String,
    val employeeId: String?,
    val username: String,
    val role: UserRole,
    val office: String?,
    val status: String,
)

fun parseLoginResponse(json: String): Result<AuthSession> = runCatching {
    val role = parseRole(requiredJsonString(json, "role"))

    AuthSession(
        token = requiredJsonString(json, "token"),
        user = AuthUser(
            id = requiredJsonLong(json, "id"),
            name = requiredJsonString(json, "name"),
            email = requiredJsonString(json, "email"),
            employeeId = optionalJsonString(json, "employee_id"),
            username = requiredJsonString(json, "username"),
            role = role,
            office = optionalJsonString(json, "office"),
            status = requiredJsonString(json, "status"),
        ),
    )
}

private fun parseRole(value: String): UserRole {
    return when (value.lowercase()) {
        "pic" -> UserRole.PIC
        "gesu" -> UserRole.GESU
        "personnel" -> UserRole.PERSONNEL
        "admin" -> UserRole.ADMIN
        else -> error("Unknown role: $value")
    }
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
