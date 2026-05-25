package com.prac.infrastructure.security

import io.ktor.server.auth.Principal

data class UserPrincipal(
    val userId: Long,
    val username: String,
    val role: String,
) : Principal
