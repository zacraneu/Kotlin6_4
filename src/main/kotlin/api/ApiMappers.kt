package com.prac.api

import com.prac.application.usecase.AuthUseCase
import com.prac.domain.model.FavoritePrize
import com.prac.domain.model.Laureate
import com.prac.domain.model.Prize
import com.prac.domain.model.User
import com.prac.dto.response.FavoritePrizeResponse
import com.prac.dto.response.LaureateResponse
import com.prac.dto.response.LoginResponse
import com.prac.dto.response.PrizeResponse
import com.prac.dto.response.UserProfileResponse

fun AuthUseCase.LoginResult.toResponse(): LoginResponse =
    LoginResponse(
        userId = userId,
        username = username,
        role = role,
        token = token,
    )

fun User.toResponse(): UserProfileResponse =
    UserProfileResponse(
        id = id,
        username = username,
        role = role,
    )

fun Prize.toResponse(): PrizeResponse =
    PrizeResponse(
        id = id,
        awardYear = awardYear,
        category = category,
        fullName = fullName,
        motivation = motivation,
        detailLink = detailLink,
        laureates = laureates.map { it.toResponse() },
    )

fun Laureate.toResponse(): LaureateResponse =
    LaureateResponse(
        id = id,
        fullName = fullName,
        portion = portion,
        motivation = motivation,
        portraitUrl = portraitUrl,
    )

fun FavoritePrize.toResponse(): FavoritePrizeResponse =
    FavoritePrizeResponse(
        addedAt = addedAt.toString(),
        prize = prize.toResponse(),
    )
