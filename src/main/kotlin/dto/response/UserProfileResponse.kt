package com.prac.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class UserProfileResponse(
    val id: Long,
    val username: String,
    val role: String,
)
