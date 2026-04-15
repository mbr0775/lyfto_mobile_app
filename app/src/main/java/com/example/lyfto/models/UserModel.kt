// File: app/src/main/java/com/example/lyfto/models/UserModel.kt

package com.example.lyfto.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    @SerialName("id")
    val id: String = "",

    @SerialName("full_name")
    val fullName: String = "",

    @SerialName("email")
    val email: String = "",

    @SerialName("avatar_url")
    val avatarUrl: String? = null,

    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class AuthRequest(
    val email: String,
    val password: String
)

@Serializable
data class SignUpRequest(
    @SerialName("full_name")
    val fullName: String,
    val email: String,
    val password: String
)

@Serializable
data class PasswordResetRequest(
    val email: String
)