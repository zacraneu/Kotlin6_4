package com.prac.infrastructure.db

import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

object UsersTable : LongIdTable("users") {
    val username = varchar("username", 100).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val role = varchar("role", 50)
}

object PrizesTable : LongIdTable("prizes") {
    val awardYear = integer("award_year")
    val category = varchar("category", 100)
    val fullName = varchar("full_name", 500).nullable()
    val motivation = text("motivation").nullable()
    val detailLink = varchar("detail_link", 500).nullable()
}

object LaureatesTable : LongIdTable("laureates") {
    val prizeId = reference("prize_id", PrizesTable, onDelete = ReferenceOption.CASCADE)
    val fullName = varchar("full_name", 250)
    val portion = varchar("portion", 20).nullable()
    val motivation = text("motivation").nullable()
    val portraitUrl = varchar("portrait_url", 500).nullable()
}

object UserPrizesTable : Table("user_prizes") {
    val userId = reference("user_id", UsersTable, onDelete = ReferenceOption.CASCADE)
    val prizeId = reference("prize_id", PrizesTable, onDelete = ReferenceOption.CASCADE)
    val addedAt = timestamp("added_at")

    override val primaryKey: PrimaryKey = PrimaryKey(userId, prizeId)
}
