package com.prac.infrastructure.repository

import com.prac.domain.model.Laureate
import com.prac.domain.model.Prize
import com.prac.domain.repository.PrizeRepository
import com.prac.infrastructure.db.LaureatesTable
import com.prac.infrastructure.db.PrizesTable
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.inList
import org.jetbrains.exposed.sql.batchInsert
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

class PostgresPrizeRepository : PrizeRepository {
    override fun getAll(): List<Prize> = transaction {
        val prizes = PrizesTable.selectAll().map(::toPrizeWithoutLaureates)
        if (prizes.isEmpty()) {
            return@transaction emptyList()
        }
        val laureatesByPrize = loadLaureatesMap(prizes.map { it.id })
        prizes.map { it.copy(laureates = laureatesByPrize[it.id].orEmpty()) }
    }

    override fun getById(id: Long): Prize? = transaction {
        val prize = PrizesTable
            .selectAll()
            .where { PrizesTable.id eq id }
            .limit(1)
            .map(::toPrizeWithoutLaureates)
            .singleOrNull()
            ?: return@transaction null

        val laureates = LaureatesTable
            .selectAll()
            .where { LaureatesTable.prizeId eq id }
            .map(::toLaureate)

        prize.copy(laureates = laureates)
    }

    override fun replaceAll(prizes: List<Prize>) {
        transaction {
            LaureatesTable.deleteAll()
            PrizesTable.deleteAll()

            prizes.forEach { prize ->
                val prizeId = PrizesTable.insertAndGetId {
                    it[awardYear] = prize.awardYear
                    it[category] = prize.category
                    it[fullName] = prize.fullName
                    it[motivation] = prize.motivation
                    it[detailLink] = prize.detailLink
                }.value

                if (prize.laureates.isNotEmpty()) {
                    LaureatesTable.batchInsert(prize.laureates) { laureate ->
                        this[LaureatesTable.prizeId] = prizeId
                        this[LaureatesTable.fullName] = laureate.fullName
                        this[LaureatesTable.portion] = laureate.portion
                        this[LaureatesTable.motivation] = laureate.motivation
                        this[LaureatesTable.portraitUrl] = laureate.portraitUrl
                    }
                }
            }
        }
    }

    override fun count(): Long = transaction {
        PrizesTable.selectAll().count()
    }

    private fun loadLaureatesMap(prizeIds: List<Long>): Map<Long, List<Laureate>> {
        if (prizeIds.isEmpty()) return emptyMap()

        return LaureatesTable
            .selectAll()
            .where { LaureatesTable.prizeId inList prizeIds }
            .map(::toLaureate)
            .groupBy { it.prizeId }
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
