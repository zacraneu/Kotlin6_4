package com.prac.domain.repository

import com.prac.domain.model.User

interface UserRepository {
    fun findByUsername(username: String): User?

    fun findById(id: Long): User?

    fun ensureSeedUsers()
}
