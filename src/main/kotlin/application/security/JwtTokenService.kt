package com.prac.application.security

interface JwtTokenService {
    fun generateToken(userId: Long, username: String, role: String): String
}
