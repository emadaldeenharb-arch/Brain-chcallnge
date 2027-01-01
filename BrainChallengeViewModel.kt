package com.brainchallenge.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brainchallenge.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen { AUTH, HOME, MUSEUM, SESSION }

data class BrainChallengeUiState(
    val screen: AppScreen = AppScreen.AUTH,
    val language: String = "ar",
    val token: String? = null,
    val player: PlayerDto? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val statusMessage: String? = null,
    val halls: List<MuseumHallDto> = emptyList(),
    val selectedHallId: String? = null,
    val artifacts: List<MuseumArtifactDto> = emptyList(),
    val activeSession: SessionDto? = null,
    val currentQuestionIndex: Int = 0,
    val lastAnswerResult: AnswerResponseDto? = null,
    val sessionSummary: SessionSummaryDto? = null
)

class BrainChallengeViewModel(baseUrl: String) : ViewModel() {
    private val _uiState = MutableStateFlow(BrainChallengeUiState())
    val uiState: StateFlow<BrainChallengeUiState> = _uiState.asStateFlow()

    val api: ApiService = ApiClientFactory.create(
        baseUrl = baseUrl,
        tokenProvider = { _uiState.value.token },
        languageProvider = { _uiState.value.language }
    )

    fun setLanguage(lang: String) {
        _uiState.update { it.copy(language = lang) }
        if (_uiState.value.token != null) {
            viewModelScope.launch {
                runCatching { api.updateMe(UpdatePlayerRequest(language = lang, platform = "android")) }
                    .onSuccess { updated -> _uiState.update { it.copy(player = updated) } }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(screen = screen, error = null, statusMessage = null) }
        if (screen == AppScreen.MUSEUM && _uiState.value.halls.isEmpty()) loadMuseumHalls()
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null, statusMessage = null) }
            runCatching { api.login(LoginRequest(email.trim(), password)) }
                .onSuccess { res ->
                    _uiState.update { it.copy(loading = false, token = res.token, player = res.player, screen = AppScreen.HOME, statusMessage = "تم تسجيل الدخول بنجاح") }
                }
                .onFailure { err -> _uiState.update { it.copy(loading = false, error = err.message ?: "فشل تسجيل الدخول") } }
        }
    }

    fun register(username: String, displayName: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null, statusMessage = null) }
            runCatching {
                api.register(RegisterRequest(username.trim(), displayName.trim(), email.trim(), password, "android", _uiState.value.language))
            }
                .onSuccess { res ->
                    _uiState.update { it.copy(loading = false, token = res.token, player = res.player, screen = AppScreen.HOME, statusMessage = "تم إنشاء الحساب بنجاح") }
                }
                .onFailure { err -> _uiState.update { it.copy(loading = false, error = err.message ?: "فشل إنشاء الحساب") } }
        }
    }

    fun logout() { _uiState.value = BrainChallengeUiState(language = _uiState.value.language) }

    fun refreshPlayer() {
        viewModelScope.launch {
            runCatching { api.getMe() }.onSuccess { me -> _uiState.update { it.copy(player = me) } }
        }
    }

    fun loadMuseumHalls() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            runCatching { api.getMuseumHalls() }
                .onSuccess { halls ->
                    val firstId = halls.firstOrNull()?.id
                    _uiState.update { it.copy(loading = false, halls = halls, selectedHallId = firstId) }
                    if (firstId != null) loadHallArtifacts(firstId)
                }
                .onFailure { err -> _uiState.update { it.copy(loading = false, error = err.message ?: "تعذر تحميل قاعات المتحف") } }
        }
    }

    fun loadHallArtifacts(hallId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, selectedHallId = hallId, error = null) }
            runCatching { api.getHallArtifacts(hallId) }
                .onSuccess { artifacts -> _uiState.update { it.copy(loading = false, artifacts = artifacts) } }
                .onFailure { err -> _uiState.update { it.copy(loading = false, error = err.message ?: "تعذر تحميل القطع الأثرية") } }
        }
    }

    fun visitArtifact(artifactId: String) {
        viewModelScope.launch {
            runCatching { api.visitArtifact(artifactId) }
                .onSuccess { res ->
                    val msg = if (res.visited) "تم تسجيل الزيارة (+" + (res.xpAwarded ?: 0) + " XP)" else null
                    _uiState.update { it.copy(statusMessage = msg) }
                    refreshPlayer()
                }
                .onFailure { err -> _uiState.update { it.copy(error = err.message ?: "تعذر تسجيل الزيارة") } }
        }
    }

    fun startSession(mode: String, hallId: String? = null, artifactId: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null, statusMessage = null, lastAnswerResult = null, sessionSummary = null) }
            runCatching { api.createSession(CreateSessionRequest(mode = mode, hallId = hallId, artifactId = artifactId)) }
                .onSuccess { session -> _uiState.update { it.copy(loading = false, activeSession = session, currentQuestionIndex = 0, screen = AppScreen.SESSION) } }
                .onFailure { err -> _uiState.update { it.copy(loading = false, error = err.message ?: "تعذر بدء الجلسة") } }
        }
    }

    fun submitAnswer(questionId: String, selectedOptionIndex: Int, elapsedSec: Int? = null) {
        val sessionId = _uiState.value.activeSession?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            runCatching { api.submitAnswer(sessionId, SubmitAnswerRequest(questionId, selectedOptionIndex, elapsedSec)) }
                .onSuccess { res -> _uiState.update { s -> s.copy(loading = false, activeSession = s.activeSession?.copy(score = res.totalScore), lastAnswerResult = res) } }
                .onFailure { err -> _uiState.update { it.copy(loading = false, error = err.message ?: "تعذر إرسال الإجابة") } }
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        val questions = state.activeSession?.questions.orEmpty()
        if (state.currentQuestionIndex + 1 < questions.size) {
            _uiState.update { it.copy(currentQuestionIndex = it.currentQuestionIndex + 1, lastAnswerResult = null) }
        } else { finishSession() }
    }

    fun finishSession() {
        val sessionId = _uiState.value.activeSession?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            runCatching { api.finishSession(sessionId) }
                .onSuccess { summary -> _uiState.update { it.copy(loading = false, sessionSummary = summary, lastAnswerResult = null) }; refreshPlayer() }
                .onFailure { err -> _uiState.update { it.copy(loading = false, error = err.message ?: "تعذر إنهاء الجلسة") } }
        }
    }
}