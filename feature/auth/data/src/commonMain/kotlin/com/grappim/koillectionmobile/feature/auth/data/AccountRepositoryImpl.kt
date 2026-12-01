package com.grappim.koillectionmobile.feature.auth.data

import com.grappim.kit.domain.resultOf
import com.grappim.koillectionmobile.core.api.getAllHydraPages
import com.grappim.koillectionmobile.feature.auth.domain.AccountRepository
import com.grappim.koillectionmobile.feature.auth.dto.UserDto
import io.ktor.client.HttpClient
import org.koin.core.annotation.Single

/**
 * `GET /api/users` answers with the logged-in user only: Koillection's `OwnershipFilter` limits
 * the `User` list to the current user. No cache: every call is a round trip.
 */
@Single(binds = [AccountRepository::class])
internal class AccountRepositoryImpl(private val httpClient: HttpClient) : AccountRepository {

    override suspend fun getDateFormat(): Result<String> = resultOf {
        httpClient.getAllHydraPages<UserDto>(USERS_PATH).single().dateFormat
    }
}

private const val USERS_PATH = "api/users"
