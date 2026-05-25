package com.prac.application

import com.prac.application.security.JwtTokenService
import com.prac.application.usecase.AuthUseCase
import com.prac.application.usecase.FavoriteUseCase
import com.prac.application.usecase.PrizeUseCase
import com.prac.config.AppConfig
import com.prac.domain.repository.FavoriteRepository
import com.prac.domain.repository.NobelSourceRepository
import com.prac.domain.repository.PrizeRepository
import com.prac.domain.repository.UserRepository
import com.prac.infrastructure.nobel.NobelApiClientRepository
import com.prac.infrastructure.repository.PostgresFavoriteRepository
import com.prac.infrastructure.repository.PostgresPrizeRepository
import com.prac.infrastructure.repository.PostgresUserRepository
import com.prac.infrastructure.security.JwtTokenServiceImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

data class AppComponents(
    val authUseCase: AuthUseCase,
    val prizeUseCase: PrizeUseCase,
    val favoriteUseCase: FavoriteUseCase,
    val userRepository: UserRepository,
)

fun buildComponents(config: AppConfig): AppComponents {
    val userRepository: UserRepository = PostgresUserRepository()
    val prizeRepository: PrizeRepository = PostgresPrizeRepository()
    val favoriteRepository: FavoriteRepository = PostgresFavoriteRepository()
    val nobelSourceRepository: NobelSourceRepository = NobelApiClientRepository(
        httpClient = buildNobelHttpClient(),
        baseUrl = config.nobel.baseUrl,
    )
    val jwtTokenService: JwtTokenService = JwtTokenServiceImpl(config.jwt)

    return AppComponents(
        authUseCase = AuthUseCase(userRepository, jwtTokenService),
        prizeUseCase = PrizeUseCase(prizeRepository, nobelSourceRepository, config.nobel.loadLimit),
        favoriteUseCase = FavoriteUseCase(favoriteRepository, prizeRepository),
        userRepository = userRepository,
    )
}

private fun buildNobelHttpClient(): HttpClient =
    HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }
