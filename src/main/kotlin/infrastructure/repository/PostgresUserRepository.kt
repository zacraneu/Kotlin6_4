package com.prac.infrastructure.repository

import com.prac.domain.model.User
import com.prac.domain.repository.UserRepository
import com.prac.infrastructure.db.UsersTable
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt

class PostgresUserRepository : UserRepository {
    override fun findByUsername(username: String): User? = transaction {
        UsersTable
            .selectAll()
            .where { UsersTable.username eq username }
            .limit(1)
            .map(::toUser)
            .singleOrNull()
    }

    override fun findById(id: Long): User? = transaction {
        UsersTable
            .selectAll()
            .where { UsersTable.id eq id }
            .limit(1)
            .map(::toUser)
            .singleOrNull()
    }

    override fun ensureSeedUsers() {
        transaction {
            seedUserIfMissing("admin", "admin", "ADMIN")
            seedUserIfMissing("user", "user", "USER")
        }
    }

    private fun seedUserIfMissing(username: String, rawPassword: String, role: String) {
        val exists = UsersTable
            .selectAll()
            .where { UsersTable.username eq username }
            .limit(1)
            .any()
        if (!exists) {
            UsersTable.insert {
                it[UsersTable.username] = username
                it[passwordHash] = BCrypt.hashpw(rawPassword, BCrypt.gensalt())
                it[UsersTable.role] = role
            }
        }
    }

    private fun toUser(row: ResultRow): User =
        User(
            id = row[UsersTable.id].value,
            username = row[UsersTable.username],
            passwordHash = row[UsersTable.passwordHash],
            role = row[UsersTable.role],
        )
}
