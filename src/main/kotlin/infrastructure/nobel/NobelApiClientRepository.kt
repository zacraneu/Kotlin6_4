package com.prac.infrastructure.nobel

import com.prac.domain.model.Laureate
import com.prac.domain.model.Prize
import com.prac.domain.repository.NobelSourceRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class NobelApiClientRepository(
    private val httpClient: HttpClient,
    private val baseUrl: String,
) : NobelSourceRepository {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun fetchPrizes(limit: Int): List<Prize> {
        val response = httpClient.get("$baseUrl/2.1/nobelPrizes?nobelPrizeYear=1901&sort=asc&limit=$limit") {
            contentType(ContentType.Application.Json)
        }.body<String>()

        val root = json.parseToJsonElement(response).jsonObject
        val prizes = root["nobelPrizes"]?.jsonArray ?: JsonArray(emptyList())

        return prizes.mapNotNull { element ->
            val prizeObject = element.jsonObject
            val year = prizeObject["awardYear"]?.asString()?.toIntOrNull() ?: return@mapNotNull null
            val category = prizeObject["category"]?.jsonObject?.get("en")?.asString() ?: return@mapNotNull null
            val fullName = prizeObject["categoryFullName"]?.jsonObject?.get("en")?.asString()
            val detailLink = prizeObject["links"]
                ?.jsonArray
                ?.firstOrNull { it.jsonObject["rel"]?.asString() == "nobelPrize" }
                ?.jsonObject
                ?.get("href")
                ?.asString()
            val laureates = prizeObject["laureates"]?.jsonArray?.mapNotNull { toLaureate(it.jsonObject) }.orEmpty()
            val motivation = laureates.firstNotNullOfOrNull { it.motivation }

            Prize(
                id = 0L,
                awardYear = year,
                category = category,
                fullName = fullName,
                motivation = motivation,
                detailLink = detailLink,
                laureates = laureates,
            )
        }
    }

    private fun toLaureate(laureate: JsonObject): Laureate {
        val portraitUrl = laureate["links"]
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
            fullName = laureate["fullName"]?.jsonObject?.get("en")?.asString()
                ?: laureate["knownName"]?.jsonObject?.get("en")?.asString()
                ?: "Unknown laureate",
            portion = laureate["portion"]?.asString(),
            motivation = laureate["motivation"]?.jsonObject?.get("en")?.asString(),
            portraitUrl = portraitUrl,
        )
    }
}

private fun JsonElement.asString(): String? =
    (this as? JsonPrimitive)?.contentOrNull
