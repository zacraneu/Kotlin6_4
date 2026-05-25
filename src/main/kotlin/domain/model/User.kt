package com.prac.domain.model

data class User(
    val id: Long,
    val username: String,
    val passwordHash: String,
    val role: String,
)
