package com.prac.domain.repository

import com.prac.domain.model.FavoritePrize

interface FavoriteRepository {
    fun getByUserId(userId: Long): List<FavoritePrize>

    fun add(userId: Long, prizeId: Long)

    fun remove(userId: Long, prizeId: Long): Boolean
}
