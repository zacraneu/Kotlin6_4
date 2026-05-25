package com.prac.domain.repository

import com.prac.domain.model.Prize

interface NobelSourceRepository {
    suspend fun fetchPrizes(limit: Int = 200): List<Prize>
}
