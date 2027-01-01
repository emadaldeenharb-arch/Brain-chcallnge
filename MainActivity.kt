package com.brainchallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.brainchallenge.ui.*

class MainActivity : ComponentActivity() {
    // Set BuildConfig.API_BASE_URL in app/build.gradle.kts (e.g. your /api/v1/ server)
    private val viewModel = BrainChallengeViewModel(baseUrl = BuildConfig.API_BASE_URL)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.uiState.collectAsState()
            val layoutDirection = if (state.language == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                MaterialTheme {
                    Surface {
                        when (state.screen) {
                            AppScreen.AUTH -> AuthScreen(state, viewModel::login, viewModel::register, viewModel::setLanguage)
                            AppScreen.HOME -> HomeScreen(state, viewModel::setLanguage, { mode -> viewModel.startSession(mode) }, { viewModel.navigateTo(AppScreen.MUSEUM) }, viewModel::logout)
                            AppScreen.MUSEUM -> MuseumScreen(state, viewModel::loadHallArtifacts, viewModel::visitArtifact, { hallId, artifactId -> viewModel.startSession("museum", hallId, artifactId) }, { viewModel.navigateTo(AppScreen.HOME) })
                            AppScreen.SESSION -> SessionScreen(state, { qId, idx -> viewModel.submitAnswer(qId, idx) }, viewModel::nextQuestion, viewModel::finishSession, { viewModel.navigateTo(AppScreen.HOME) })
                        }
                    }
                }
            }
        }
    }
}