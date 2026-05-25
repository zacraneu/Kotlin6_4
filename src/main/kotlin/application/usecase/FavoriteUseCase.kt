package com.prac.application.usecase

import com.prac.domain.exception.NotFoundException
import com.prac.domain.model.FavoritePrize
import com.prac.domain.repository.FavoriteRepository
import com.prac.domain.repository.PrizeRepository

class FavoriteUseCase(
    private val favoriteRepository: FavoriteRepository,
    private val prizeRepository: PrizeRepository,
) {
    fun getFavorites(userId: Long): List<FavoritePrize> = favoriteRepository.getByUserId(userId)

    fun addFavorite(userId: Long, prizeId: Long) {
        if (prizeRepository.getById(prizeId) == null) {
            throw NotFoundException("Prize $prizeId not found")
        }
        favoriteRepository.add(userId, prizeId)
    }

    fun removeFavorite(userId: Long, prizeId: Long): Boolean {
        if (prizeRepository.getById(prizeId) == null) {
            throw NotFoundException("Prize $prizeId not found")
        }
        return favoriteRepository.remove(userId, prizeId)
    }
}
