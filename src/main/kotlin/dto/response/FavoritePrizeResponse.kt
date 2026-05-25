package com.prac.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class FavoritePrizeResponse(
    val addedAt: String,
    val prize: PrizeResponse,
)
