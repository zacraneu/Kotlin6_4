package com.prac.config

data class DatabaseConfig(
    val jdbcUrl: String,
    val username: String?,
    val password: String?,
    val maxPoolSize: Int,
    val autoMigrate: Boolean,
    val seedUsersOnStartup: Boolean,
)
