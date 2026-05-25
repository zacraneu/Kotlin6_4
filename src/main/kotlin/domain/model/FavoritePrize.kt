package com.prac.domain.model

import java.time.Instant

data class FavoritePrize(
    val userId: Long,
    val prize: Prize,
    val addedAt: Instant,
)
