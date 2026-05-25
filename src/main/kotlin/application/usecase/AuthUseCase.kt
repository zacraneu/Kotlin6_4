package com.prac.application.usecase

import com.prac.application.security.JwtTokenService
import com.prac.domain.exception.UnauthorizedException
import com.prac.domain.exception.ValidationException
import com.prac.domain.model.User
import com.prac.domain.repository.UserRepository
import org.mindrot.jbcrypt.BCrypt

class AuthUseCase(
    private val userRepository: UserRepository,
    private val jwtTokenService: JwtTokenService,
) {
    data class LoginResult(
        val userId: Long,
        val username: String,
        val role: String,
        val token: String,
    )

    fun login(username: String, password: String): LoginResult {
        if (username.isBlank()) throw ValidationException("Username is required")
        if (password.isBlank()) throw ValidationException("Password is required")

        val user = userRepository.findByUsername(username)
            ?: throw UnauthorizedException("Invalid credentials")

        if (!BCrypt.checkpw(password, user.passwordHash)) {
            throw UnauthorizedException("Invalid credentials")
        }

        return LoginResult(
            userId = user.id,
            username = user.username,
            role = user.role,
            token = jwtTokenService.generateToken(user.id, user.username, user.role),
        )
    }

    fun getUserProfile(userId: Long): User =
        userRepository.findById(userId) ?: throw UnauthorizedException("User not found")
}
