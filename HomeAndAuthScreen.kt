package com.brainchallenge.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

private data class GameModeOption(val id: String, val labelAr: String, val labelEn: String)

private val GAME_MODES = listOf(
    GameModeOption("daily", "التحدي اليومي", "Daily Challenge"),
    GameModeOption("quick", "لعب سريع", "Quick Play"),
    GameModeOption("museum", "المتحف المصري التفاعلي", "Egyptian Museum"),
    GameModeOption("survival", "وضع البقاء", "Survival"),
    GameModeOption("time_attack", "سباق الزمن", "Time Attack")
)

private val SUPPORTED_LANGUAGES = listOf("ar", "en", "fr", "zh", "es", "ru")

@Composable
fun AuthScreen(state: BrainChallengeUiState, onLogin: (String, String) -> Unit, onRegister: (String, String, String, String) -> Unit, onLanguageChange: (String) -> Unit) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("تحدي العقل – Brain Challenge", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SUPPORTED_LANGUAGES.forEach { lang -> FilterChip(selected = state.language == lang, onClick = { onLanguageChange(lang) }, label = { Text(lang.uppercase()) }) }
        }
        Spacer(Modifier.height(16.dp))
        if (isRegisterMode) {
            OutlinedTextField(username, { username = it }, label = { Text("اسم المستخدم") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(displayName, { displayName = it }, label = { Text("الاسم المعروض") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }
        OutlinedTextField(email, { email = it }, label = { Text("البريد الإلكتروني") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(password, { password = it }, label = { Text("كلمة المرور") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); Spacer(Modifier.height(8.dp)) }
        Button(onClick = { if (isRegisterMode) onRegister(username, displayName, email, password) else onLogin(email, password) }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
            Text(if (isRegisterMode) "إنشاء حساب" else "تسجيل الدخول")
        }
        TextButton(onClick = { isRegisterMode = !isRegisterMode }) { Text(if (isRegisterMode) "لديك حساب؟ تسجيل الدخول" else "مستخدم جديد؟ إنشاء حساب") }
    }
}

@Composable
fun HomeScreen(state: BrainChallengeUiState, onLanguageChange: (String) -> Unit, onStartMode: (String) -> Unit, onOpenMuseum: () -> Unit, onLogout: () -> Unit) {
    val player = state.player ?: return
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("مرحباً، " + player.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("المستوى: " + player.level + " | XP: " + player.xp + " | العملات: " + player.coins)
                }
                TextButton(onClick = onLogout) { Text("خروج") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SUPPORTED_LANGUAGES.forEach { lang -> FilterChip(selected = state.language == lang, onClick = { onLanguageChange(lang) }, label = { Text(lang.uppercase()) }) }
            }
        }
        state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
        state.statusMessage?.let { item { Text(it, color = MaterialTheme.colorScheme.primary) } }
        item { Text("اختر وضع اللعب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        items(GAME_MODES) { mode ->
            ElevatedCard(onClick = { if (mode.id == "museum") onOpenMuseum() else onStartMode(mode.id) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) { Text(if (state.language == "ar") mode.labelAr else mode.labelEn, style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}