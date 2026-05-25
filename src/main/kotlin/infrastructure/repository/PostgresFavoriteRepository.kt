package com.prac.infrastructure.repository

import com.prac.domain.model.FavoritePrize
import com.prac.domain.model.Laureate
import com.prac.domain.model.Prize
import com.prac.domain.repository.FavoriteRepository
import com.prac.infrastructure.db.LaureatesTable
import com.prac.infrastructure.db.PrizesTable
import com.prac.infrastructure.db.UserPrizesTable
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.inList
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertIgnore
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
class PostgresFavoriteRepository : FavoriteRepository {
    override fun getByUserId(userId: Long): List<FavoritePrize> = transaction {
        val favoriteRows = UserPrizesTable
            .selectAll()
            .where { UserPrizesTable.userId eq userId }
            .toList()

        if (favoriteRows.isEmpty()) return@transaction emptyList()

        val prizeIds = favoriteRows.map { it[UserPrizesTable.prizeId].value }
        val prizes = PrizesTable
            .selectAll()
            .where { PrizesTable.id inList prizeIds }
            .map(::toPrizeWithoutLaureates)
            .associateBy { it.id }

        val laureatesByPrize = LaureatesTable
            .selectAll()
            .where { LaureatesTable.prizeId inList prizeIds }
            .map(::toLaureate)
            .groupBy { it.prizeId }

        favoriteRows.mapNotNull { row ->
            val prizeId = row[UserPrizesTable.prizeId].value
            val prize = prizes[prizeId] ?: return@mapNotNull null
            FavoritePrize(
                userId = userId,
                prize = prize.copy(laureates = laureatesByPrize[prizeId].orEmpty()),
                addedAt = row[UserPrizesTable.addedAt],
            )
        }
    }

    override fun add(userId: Long, prizeId: Long) {
        transaction {
            UserPrizesTable.insertIgnore {
                it[UserPrizesTable.userId] = userId
                it[UserPrizesTable.prizeId] = prizeId
                it[addedAt] = java.time.Instant.now()
            }
        }
    }

    override fun remove(userId: Long, prizeId: Long): Boolean = transaction {
        UserPrizesTable.deleteWhere {
            (UserPrizesTable.userId eq userId) and (UserPrizesTable.prizeId eq prizeId)
        } > 0
    }

    private fun toPrizeWithoutLaureates(row: ResultRow): Prize =
        Prize(
            id = row[PrizesTable.id].value,
            awardYear = row[PrizesTable.awardYear],
            category = row[PrizesTable.category],
            fullName = row[PrizesTable.fullName],
            motivation = row[PrizesTable.motivation],
            detailLink = row[PrizesTable.detailLink],
            laureates = emptyList(),
        )

    private fun toLaureate(row: ResultRow): Laureate =
        Laureate(
            id = row[LaureatesTable.id].value,
            prizeId = row[LaureatesTable.prizeId].value,
            fullName = row[LaureatesTable.fullName],
            portion = row[LaureatesTable.portion],
            motivation = row[LaureatesTable.motivation],
            portraitUrl = row[LaureatesTable.portraitUrl],
        )
}
