package com.brainchallenge.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun MuseumScreen(state: BrainChallengeUiState, onSelectHall: (String) -> Unit, onVisitArtifact: (String) -> Unit, onStartArtifactQuiz: (String, String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("المتحف المصري التفاعلي", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack) { Text("رجوع") }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.statusMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.halls) { hall -> FilterChip(selected = state.selectedHallId == hall.id, onClick = { onSelectHall(hall.id) }, label = { Text(hall.name) }) }
        }
        Spacer(Modifier.height(12.dp))
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.artifacts) { artifact ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(artifact.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        artifact.era?.let { Text(it, style = MaterialTheme.typography.labelMedium) }
                        artifact.summary?.let { Spacer(Modifier.height(4.dp)); Text(it, style = MaterialTheme.typography.bodyMedium) }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onVisitArtifact(artifact.id) }) { Text("تسجيل الزيارة") }
                            Button(onClick = { onStartArtifactQuiz(artifact.hallId, artifact.id) }, enabled = artifact.isUnlocked) { Text("ابدأ الاختبار") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SessionScreen(state: BrainChallengeUiState, onSubmitAnswer: (String, Int) -> Unit, onNextQuestion: () -> Unit, onFinishSession: () -> Unit, onBackHome: () -> Unit) {
    val summary = state.sessionSummary
    if (summary != null) {
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center) {
            Text("ملخص الجلسة", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("النقاط الإجمالية: " + summary.totalScore)
            Text("XP المكتسب: " + summary.xpEarned)
            Text("العملات المكتسبة: " + summary.coinsEarned)
            Text("الإجابات الصحيحة: " + summary.correctCount + " / " + summary.totalQuestions)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBackHome, modifier = Modifier.fillMaxWidth()) { Text("العودة للرئيسية") }
        }
        return
    }
    val session = state.activeSession ?: return
    val questions = session.questions
    val question = questions.getOrNull(state.currentQuestionIndex)
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("سؤال " + (state.currentQuestionIndex + 1) + " من " + questions.size, style = MaterialTheme.typography.titleMedium)
            Text("النقاط: " + session.score, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (question != null) {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(question.points.toString() + " نقطة • " + question.timeLimitSec + " ثانية • " + question.difficulty, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(question.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                }
            }
            question.options.forEachIndexed { idx, optionText ->
                Button(onClick = { onSubmitAnswer(question.id, idx) }, enabled = state.lastAnswerResult == null && !state.loading, modifier = Modifier.fillMaxWidth()) { Text(optionText) }
            }
            state.lastAnswerResult?.let { res ->
                val label = if (res.correct) "إجابة صحيحة! (+" + res.pointsAwarded + " نقطة)" else "إجابة غير صحيحة"
                Text(label, color = if (res.correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                Button(onClick = onNextQuestion, modifier = Modifier.fillMaxWidth()) { Text(if (state.currentQuestionIndex + 1 < questions.size) "السؤال التالي" else "إنهاء الجلسة") }
            }
        } else {
            Text("لا توجد أسئلة في هذه الجلسة.")
            Button(onClick = onFinishSession) { Text("إنهاء الجلسة") }
        }
    }
}