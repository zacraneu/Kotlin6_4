package com.prac.tools

import com.prac.config.DatabaseConfig
import com.prac.domain.model.Laureate
import com.prac.domain.model.Prize
import com.prac.infrastructure.db.DatabaseFactory
import com.prac.infrastructure.repository.PostgresPrizeRepository
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File

fun main(args: Array<String>) {
    val samplePath = args.firstOrNull() ?: "sample.json"
    val file = File(samplePath)
    require(file.exists()) { "Sample file not found: ${file.absolutePath}" }

    val data = file.readText()
    val prizes = parsePrizes(data)

    val databaseConfig = DatabaseConfig(
        jdbcUrl = envOrDefault(
            "DATABASE_JDBC_URL",
            "jdbc:postgresql://ep-shiny-star-al41oiuw-pooler.c-3.eu-central-1.aws.neon.tech/neondb?user=neondb_owner&password=npg_Ec53DOnMyPCm&sslmode=require&channelBinding=require",
        ),
        username = System.getenv("DATABASE_USERNAME")?.takeIf { it.isNotBlank() },
        password = System.getenv("DATABASE_PASSWORD")?.takeIf { it.isNotBlank() },
        maxPoolSize = envOrDefault("DATABASE_MAX_POOL_SIZE", "5").toIntOrNull() ?: 5,
        autoMigrate = true,
        seedUsersOnStartup = false,
    )

    DatabaseFactory.init(databaseConfig)
    val repository = PostgresPrizeRepository()
    repository.replaceAll(prizes)

    println("Seed complete: ${prizes.size} prizes loaded from $samplePath")
    println("Rows in database (prizes): ${repository.count()}")
}

private fun parsePrizes(raw: String): List<Prize> {
    val root = Json { ignoreUnknownKeys = true }.parseToJsonElement(raw).jsonObject
    val prizesArray = root["nobelPrizes"]?.jsonArray ?: JsonArray(emptyList())

    return prizesArray.mapNotNull { prizeElement ->
        val prize = prizeElement.jsonObject
        val awardYear = prize["awardYear"]?.asString()?.toIntOrNull() ?: return@mapNotNull null
        val category = prize["category"]?.jsonObject?.get("en")?.asString() ?: return@mapNotNull null
        val fullName = prize["categoryFullName"]?.jsonObject?.get("en")?.asString()
        val detailLink = prize["links"]
            ?.jsonArray
            ?.firstOrNull { link -> link.jsonObject["rel"]?.asString() == "nobelPrize" }
            ?.jsonObject
            ?.get("href")
            ?.asString()

        val laureates = prize["laureates"]?.jsonArray?.mapNotNull { toLaureate(it.jsonObject) }.orEmpty()
        val motivation = laureates.firstNotNullOfOrNull { it.motivation }

        Prize(
            id = 0L,
            awardYear = awardYear,
            category = category,
            fullName = fullName,
            motivation = motivation,
            detailLink = detailLink,
            laureates = laureates,
        )
    }
}

private fun toLaureate(raw: JsonObject): Laureate {
    val portraitUrl = raw["links"]
        ?.jsonArray
        ?.firstOrNull { link ->
            val rel = link.jsonObject["rel"]?.asString()
            rel == "photo" || rel == "wikipedia"
        }
        ?.jsonObject
        ?.get("href")
        ?.asString()

    return Laureate(
        id = 0L,
        prizeId = 0L,
        fullName = raw["fullName"]?.jsonObject?.get("en")?.asString()
            ?: raw["knownName"]?.jsonObject?.get("en")?.asString()
            ?: "Unknown laureate",
        portion = raw["portion"]?.asString(),
        motivation = raw["motivation"]?.jsonObject?.get("en")?.asString(),
        portraitUrl = portraitUrl,
    )
}

private fun JsonElement.asString(): String? = runCatching { this.jsonPrimitive.content }.getOrNull()

private fun envOrDefault(name: String, defaultValue: String): String =
    System.getenv(name)?.takeIf { it.isNotBlank() } ?: defaultValue
