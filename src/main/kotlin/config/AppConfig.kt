package com.prac.config

import io.ktor.server.application.ApplicationEnvironment

data class NobelConfig(
    val baseUrl: String,
    val loadLimit: Int,
)

data class AppConfig(
    val jwt: JwtConfig,
    val database: DatabaseConfig,
    val nobel: NobelConfig,
)

fun ApplicationEnvironment.loadAppConfig(): AppConfig =
    AppConfig(
        jwt = JwtConfig(
            domain = propertyOrDefault("jwt.domain", "https://jwt-provider-domain/"),
            audience = propertyOrDefault("jwt.audience", "jwt-audience"),
            realm = propertyOrDefault("jwt.realm", "prize app"),
            secret = propertyOrDefault("jwt.secret", "replace-me"),
            ttlMinutes = longPropertyOrDefault("jwt.ttlMinutes", 60L),
        ),
        database = DatabaseConfig(
            jdbcUrl = propertyOrDefault("database.jdbcUrl", "jdbc:postgresql://localhost:5432/prac4"),
            username = propertyOrNull("database.username"),
            password = propertyOrNull("database.password"),
            maxPoolSize = intPropertyOrDefault("database.maxPoolSize", 5),
            autoMigrate = booleanPropertyOrDefault("database.autoMigrate", false),
            seedUsersOnStartup = booleanPropertyOrDefault("database.seedUsersOnStartup", false),
        ),
        nobel = NobelConfig(
            baseUrl = propertyOrDefault("nobel.baseUrl", "https://api.nobelprize.org"),
            loadLimit = intPropertyOrDefault("nobel.loadLimit", 200),
        ),
    )

private fun ApplicationEnvironment.propertyOrDefault(path: String, defaultValue: String): String =
    config.propertyOrNull(path)?.getString() ?: defaultValue

private fun ApplicationEnvironment.propertyOrNull(path: String): String? =
    config.propertyOrNull(path)?.getString()?.takeIf { it.isNotBlank() }

private fun ApplicationEnvironment.longPropertyOrDefault(path: String, defaultValue: Long): Long =
    config.propertyOrNull(path)?.getString()?.toLongOrNull() ?: defaultValue

private fun ApplicationEnvironment.intPropertyOrDefault(path: String, defaultValue: Int): Int =
    config.propertyOrNull(path)?.getString()?.toIntOrNull() ?: defaultValue

private fun ApplicationEnvironment.booleanPropertyOrDefault(path: String, defaultValue: Boolean): Boolean =
    config.propertyOrNull(path)?.getString()?.toBooleanStrictOrNull() ?: defaultValue
