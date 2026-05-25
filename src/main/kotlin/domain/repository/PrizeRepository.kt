package com.prac.domain.repository

import com.prac.domain.model.Prize

interface PrizeRepository {
    fun getAll(): List<Prize>

    fun getById(id: Long): Prize?

    fun replaceAll(prizes: List<Prize>)

    fun count(): Long
}
