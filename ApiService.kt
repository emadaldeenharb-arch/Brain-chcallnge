package com.brainchallenge.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// Brain Challenge (تحدي العقل) — Android API Service (Kotlin / Retrofit)
// Base URL example: "https://your-domain.com/api/v1/"

data class PlayerDto(
    val id: String,
    val username: String,
    val displayName: String,
    val email: String? = null,
    val level: Int,
    val xp: Int,
    val coins: Int,
    val platform: String,
    val language: String? = "ar",
    val badges: List<String> = emptyList()
)

data class AuthResponseDto(
    val token: String,
    val player: PlayerDto
)

data class RegisterRequest(
    val username: String,
    val displayName: String,
    val email: String,
    val password: String,
    val platform: String = "android",
    val language: String = "ar"
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UpdatePlayerRequest(
    val displayName: String? = null,
    val language: String? = null,
    val platform: String? = null
)

data class QuestionDto(
    val id: String,
    val category: String,
    val difficulty: String,
    val prompt: String,
    val options: List<String>,
    val timeLimitSec: Int,
    val points: Int,
    val artifactId: String? = null
)

data class SessionDto(
    val id: String,
    val mode: String,
    val status: String,
    val score: Int,
    val questions: List<QuestionDto> = emptyList()
)

data class CreateSessionRequest(
    val mode: String, // daily | quick | museum | survival | time_attack
    val hallId: String? = null,
    val artifactId: String? = null
)

data class SubmitAnswerRequest(
    val questionId: String,
    val selectedOptionIndex: Int,
    val elapsedSec: Int? = null
)

data class AnswerResponseDto(
    val correct: Boolean,
    val pointsAwarded: Int,
    val totalScore: Int,
    val correctOptionIndex: Int? = null
)

data class SessionSummaryDto(
    val sessionId: String,
    val totalScore: Int,
    val xpEarned: Int,
    val coinsEarned: Int,
    val correctCount: Int,
    val totalQuestions: Int
)

data class MuseumHallDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0
)

data class MuseumArtifactDto(
    val id: String,
    val hallId: String,
    val name: String,
    val era: String? = null,
    val summary: String? = null,
    val mediaPath: String? = null,
    val interactiveQuizIds: List<String> = emptyList(),
    val isUnlocked: Boolean = false
)

data class VisitArtifactResponseDto(
    val visited: Boolean,
    val xpAwarded: Int? = null
)

data class LeaderboardEntryDto(
    val rank: Int,
    val playerId: String,
    val displayName: String,
    val score: Int,
    val level: Int
)

data class AchievementDto(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val unlockedAt: String? = null
)

interface ApiService {
    // 1. Auth & Players
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponseDto

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponseDto

    @GET("players/me")
    suspend fun getMe(): PlayerDto

    @PATCH("players/me")
    suspend fun updateMe(@Body request: UpdatePlayerRequest): PlayerDto

    // 2. Sessions & Gameplay
    @POST("sessions")
    suspend fun createSession(@Body request: CreateSessionRequest): SessionDto

    @GET("sessions/{sessionId}")
    suspend fun getSession(@Path("sessionId") sessionId: String): SessionDto

    @POST("sessions/{sessionId}/answers")
    suspend fun submitAnswer(
        @Path("sessionId") sessionId: String,
        @Body request: SubmitAnswerRequest
    ): AnswerResponseDto

    @POST("sessions/{sessionId}/finish")
    suspend fun finishSession(@Path("sessionId") sessionId: String): SessionSummaryDto

    // 3. Egyptian Museum
    @GET("museum/halls")
    suspend fun getMuseumHalls(): List<MuseumHallDto>

    @GET("museum/halls/{hallId}/artifacts")
    suspend fun getHallArtifacts(@Path("hallId") hallId: String): List<MuseumArtifactDto>

    @GET("museum/artifacts/{artifactId}")
    suspend fun getArtifact(@Path("artifactId") artifactId: String): MuseumArtifactDto

    @POST("museum/artifacts/{artifactId}/visit")
    suspend fun visitArtifact(@Path("artifactId") artifactId: String): VisitArtifactResponseDto

    // 4. Leaderboard & Achievements
    @GET("leaderboard")
    suspend fun getLeaderboard(@Query("scope") scope: String = "global"): List<LeaderboardEntryDto>

    @GET("achievements")
    suspend fun getAchievements(): List<AchievementDto>
}

class AuthLanguageInterceptor(
    private val tokenProvider: () -> String?,
    private val languageProvider: () -> String = { "ar" }
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
            .header("Accept-Language", languageProvider())
        tokenProvider()?.takeIf { it.isNotBlank() }?.let { token ->
            builder.header("Authorization", "Bearer $token")
        }
        return chain.proceed(builder.build())
    }
}

object ApiClientFactory {
    fun create(
        baseUrl: String,
        tokenProvider: () -> String?,
        languageProvider: () -> String = { "ar" }
    ): ApiService {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthLanguageInterceptor(tokenProvider, languageProvider))
            .build()

        return Retrofit.Builder()
            .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
