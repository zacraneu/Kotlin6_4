package com.prac.domain.model

data class Prize(
    val id: Long,
    val awardYear: Int,
    val category: String,
    val fullName: String?,
    val motivation: String?,
    val detailLink: String?,
    val laureates: List<Laureate>,
)
