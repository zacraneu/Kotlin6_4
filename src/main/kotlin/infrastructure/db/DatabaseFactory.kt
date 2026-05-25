package com.prac.infrastructure.db

import com.prac.config.DatabaseConfig
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init(config: DatabaseConfig) {
        val credentials = parseCredentialsFromJdbcUrl(config.jdbcUrl)
        val effectiveUsername = config.username?.takeIf { it.isNotBlank() } ?: credentials.username
        val effectivePassword = config.password?.takeIf { it.isNotBlank() } ?: credentials.password

        initializeWithRetry(maxAttempts = 5, delayMs = 1500) {
            val hikari = HikariConfig().apply {
                jdbcUrl = config.jdbcUrl
                if (!effectiveUsername.isNullOrBlank()) {
                    username = effectiveUsername
                }
                if (!effectivePassword.isNullOrBlank()) {
                    password = effectivePassword
                }
                maximumPoolSize = config.maxPoolSize
                driverClassName = "org.postgresql.Driver"
                transactionIsolation = "TRANSACTION_REPEATABLE_READ"
                connectionTimeout = 20000
                validationTimeout = 5000
                initializationFailTimeout = 20000
                validate()
            }

            val dataSource = HikariDataSource(hikari)
            Database.connect(dataSource)

            if (config.autoMigrate) {
                transaction {
                    SchemaUtils.createMissingTablesAndColumns(UsersTable, PrizesTable, LaureatesTable, UserPrizesTable)
                }
            }
        }
    }
}

private data class JdbcCredentials(
    val username: String?,
    val password: String?,
)

private fun parseCredentialsFromJdbcUrl(jdbcUrl: String): JdbcCredentials {
    val query = jdbcUrl.substringAfter('?', "")
    if (query.isBlank()) return JdbcCredentials(username = null, password = null)

    val params = query.split("&")
        .mapNotNull { part ->
            val key = part.substringBefore("=", "").trim()
            val value = part.substringAfter("=", "").trim()
            if (key.isEmpty()) null else key to value
        }
        .toMap()

    return JdbcCredentials(
        username = params["user"]?.takeIf { it.isNotBlank() },
        password = params["password"]?.takeIf { it.isNotBlank() },
    )
}

private fun initializeWithRetry(maxAttempts: Int, delayMs: Long, block: () -> Unit) {
    var attempt = 1
    var lastException: Exception? = null

    while (attempt <= maxAttempts) {
        try {
            block()
            return
        } catch (exception: Exception) {
            lastException = exception
            if (attempt == maxAttempts) {
                throw exception
            }
            Thread.sleep(delayMs)
            attempt++
        }
    }

    throw lastException ?: IllegalStateException("Database initialization failed without exception")
}
