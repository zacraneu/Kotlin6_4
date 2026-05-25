package com.prac.infrastructure.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.prac.application.security.JwtTokenService
import com.prac.config.JwtConfig
import java.time.Instant
import java.time.temporal.ChronoUnit

class JwtTokenServiceImpl(
    private val jwtConfig: JwtConfig,
) : JwtTokenService {
    override fun generateToken(userId: Long, username: String, role: String): String {
        val now = Instant.now()
        val expiresAt = now.plus(jwtConfig.ttlMinutes, ChronoUnit.MINUTES)
        return JWT.create()
            .withAudience(jwtConfig.audience)
            .withIssuer(jwtConfig.domain)
            .withClaim("userId", userId)
            .withClaim("username", username)
            .withClaim("role", role)
            .withIssuedAt(now)
            .withExpiresAt(expiresAt)
            .sign(Algorithm.HMAC256(jwtConfig.secret))
    }
}
