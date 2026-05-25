package com.prac.domain.model

data class Laureate(
    val id: Long,
    val prizeId: Long,
    val fullName: String,
    val portion: String?,
    val motivation: String?,
    val portraitUrl: String?,
)
