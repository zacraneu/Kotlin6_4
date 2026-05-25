package com.prac.application.usecase

import com.prac.domain.model.Prize
import com.prac.domain.repository.NobelSourceRepository
import com.prac.domain.repository.PrizeRepository

class PrizeUseCase(
    private val prizeRepository: PrizeRepository,
    private val nobelSourceRepository: NobelSourceRepository,
    private val loadLimit: Int,
) {
    suspend fun getPrizesWithCacheRefresh(): List<Prize> {
        if (prizeRepository.count() == 0L) {
            val fromApi = nobelSourceRepository.fetchPrizes(loadLimit)
            if (fromApi.isNotEmpty()) {
                prizeRepository.replaceAll(fromApi)
            }
        }
        return prizeRepository.getAll()
    }

    fun getPrizeById(prizeId: Long): Prize? = prizeRepository.getById(prizeId)
}
