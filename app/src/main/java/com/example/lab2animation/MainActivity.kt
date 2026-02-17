package com.example.lab2animation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab2animation.ui.theme.Lab2AnimationTheme
import kotlinx.coroutines.delay

//ТЗ Пункт 3: Enum для состояний настроения
enum class Mood(val emoji: String, val label: String) {
    Happy("😊", "Счастлив"),
    Neutral("😐", "Нормально"),
    Angry("😠", "Зол"),
    Sad("😢", "Грустно")
}

//История записей настроения
data class MoodRecord(val mood: Mood, val note: String, val timestamp: Long)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Lab2AnimationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MoodTrackerApp()
                }
            }
        }
    }
}

@Composable
fun MoodTrackerApp() {
    var currentMood by remember { mutableStateOf<Mood?>(null) }
    var showDetails by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf("Tracker") }
    var moodHistory by remember { mutableStateOf<List<MoodRecord>>(emptyList()) }
    var noteText by remember { mutableStateOf("") }

    // ТЗ Пункт 1: animateColorAsState для фона (место 1)
    val backgroundColor by animateColorAsState(
        targetValue = when (currentMood) {
            Mood.Happy -> Color(0xFFE8F5E9)
            Mood.Angry -> Color(0xFFFFEBEE)
            Mood.Sad -> Color(0xFFE3F2FD)
            Mood.Neutral -> Color(0xFFF5F5F5)
            null -> Color(0xFFFAFAFA)
        },
        animationSpec = tween(500),
        label = "bgColorAnim"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = backgroundColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "📊 Трекер Настроения",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // ТЗ Пункт 5 (Optional): AnimatedContent для переключения экранов
        AnimatedContent(
            targetState = currentTab,
            label = "tabSwitch"
        ) { tab ->
            if (tab == "Tracker") {
                TrackerScreen(
                    currentMood = currentMood,
                    onMoodChange = { currentMood = it },
                    showDetails = showDetails,
                    onToggleDetails = { showDetails = !showDetails },
                    isSaving = isSaving,
                    onSaveClick = {
                        if (currentMood != null) {
                            isSaving = true
                            moodHistory = moodHistory + MoodRecord(
                                mood = currentMood!!,
                                note = noteText,
                                timestamp = System.currentTimeMillis()
                            )
                        }
                    },
                    noteText = noteText,
                    onNoteChange = { noteText = it }
                )
            } else {
                HistoryScreen(history = moodHistory)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Кнопки переключения вкладок
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { currentTab = "Tracker" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentTab == "Tracker") Color.Blue else Color.LightGray
                )
            ) { Text("Трекер") }

            Button(
                onClick = { currentTab = "History" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentTab == "History") Color.Blue else Color.LightGray
                )
            ) { Text("История") }
        }

        // Симуляция сохранения
        if (isSaving) {
            LaunchedEffect(Unit) {
                delay(2000)
                isSaving = false
                currentMood = null
                noteText = ""
                showDetails = false
            }
        }
    }
}

@Composable
fun TrackerScreen(
    currentMood: Mood?,
    onMoodChange: (Mood) -> Unit,
    showDetails: Boolean,
    onToggleDetails: () -> Unit,
    isSaving: Boolean,
    onSaveClick: () -> Unit,
    noteText: String,
    onNoteChange: (String) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            "Как вы себя чувствуете?",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )

        // ТЗ Пункт 3: updateTransition для синхронизации 2+ свойств
        val transition = updateTransition(targetState = currentMood, label = "moodTransition")

        val iconScale by transition.animateFloat(label = "iconScale") { mood ->
            when (mood) {
                Mood.Happy -> 1.3f
                Mood.Angry -> 0.85f
                Mood.Sad -> 0.9f
                Mood.Neutral -> 1.0f
                null -> 1.0f
            }
        }

        val iconColorInt by transition.animateInt(label = "iconColor") { mood ->
            when (mood) {
                Mood.Happy -> 0xFF4CAF50.toInt()
                Mood.Angry -> 0xFFF44336.toInt()
                Mood.Sad -> 0xFF2196F3.toInt()
                Mood.Neutral -> 0xFF808080.toInt()
                null -> 0xFFC0C0C0.toInt()
            }
        }
        val iconColor = Color(iconColorInt)

        val iconRotation by transition.animateFloat(label = "iconRotation") { mood ->
            when (mood) {
                Mood.Angry -> 15f
                Mood.Happy -> -10f
                Mood.Sad -> -5f
                Mood.Neutral -> 0f
                null -> 0f
            }
        }

        // Кнопки выбора настроения
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MoodButton(mood = Mood.Happy, currentMood = currentMood, onChange = onMoodChange)
            MoodButton(mood = Mood.Neutral, currentMood = currentMood, onChange = onMoodChange)
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MoodButton(mood = Mood.Angry, currentMood = currentMood, onChange = onMoodChange)
            MoodButton(mood = Mood.Sad, currentMood = currentMood, onChange = onMoodChange)
        }

        // Центральная иконка с updateTransition анимацией
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(color = iconColor, shape = CircleShape)
                .scale(iconScale)
                .graphicsLayer { rotationZ = iconRotation }
                .clickable { currentMood?.let { onMoodChange(it) } },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = currentMood?.emoji ?: "❓",
                fontSize = 50.sp
            )
        }

        Text(
            text = currentMood?.label ?: "Выберите настроение",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )

        // Кнопка показа деталей
        Button(onClick = onToggleDetails) {
            Text(if (showDetails) "Скрыть заметку" else "Добавить заметку")
        }

        // ТЗ Пункт 2: AnimatedVisibility с кастомными enter/exit
        AnimatedVisibility(
            visible = showDetails,
            enter = fadeIn(animationSpec = tween(400)) +
                    slideInVertically(initialOffsetY = { -it / 2 }) +
                    expandVertically(),
            exit = fadeOut(animationSpec = tween(300)) +
                    slideOutVertically(targetOffsetY = { it / 2 }) +
                    shrinkVertically()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Почему вы так себя чувствуете?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = noteText,
                        onValueChange = onNoteChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Напишите вашу заметку...") },
                        maxLines = 4
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ТЗ Пункт 4: rememberInfiniteTransition (пульсация кнопки)
        PulsingSaveButton(
            isSaving = isSaving,
            enabled = currentMood != null,
            onClick = onSaveClick
        )
    }
}

@Composable
fun MoodButton(mood: Mood, currentMood: Mood?, onChange: (Mood) -> Unit) {
    //  ТЗ Пункт 1: animateFloatAsState для масштаба (место 2)
    val scale by animateFloatAsState(
        targetValue = if (currentMood == mood) 1.2f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "btnScale"
    )

    // ТЗ Пункт 1: animateColorAsState для цвета (место 3)
    val color by animateColorAsState(
        targetValue = if (currentMood == mood) Color.Blue else Color.LightGray,
        label = "btnColor"
    )

    Box(
        modifier = Modifier
            .size(60.dp)
            .scale(scale)
            .background(color = color, shape = CircleShape)
            .clickable { onChange(mood) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mood.emoji,
            fontSize = 30.sp
        )
    }
}

@Composable
fun PulsingSaveButton(isSaving: Boolean, enabled: Boolean, onClick: () -> Unit) {
    // ТЗ Пункт 4: rememberInfiniteTransition
    val infiniteTransition = rememberInfiniteTransition(label = "savePulse")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Button(
        onClick = onClick,
        enabled = enabled && !isSaving,
        modifier = Modifier
            .scale(if (isSaving) scale else 1f)
            .graphicsLayer { this.alpha = if (isSaving) alpha else 1f }
    ) {
        Text(
            text = if (isSaving) "⏳ Сохранение..." else "💾 Сохранить настроение",
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun HistoryScreen(history: List<MoodRecord>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "История настроений",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (history.isEmpty()) {
            Text(
                "Пока нет записей",
                color = Color.Gray,
                fontSize = 16.sp
            )
        } else {
            history.reversed().forEach { record ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${record.mood.emoji} ${record.mood.label}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = android.text.format.DateFormat.format("dd.MM HH:mm", record.timestamp).toString(),
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                    if (record.note.isNotEmpty()) {
                        Text(
                            text = record.note,
                            modifier = Modifier.padding(top = 8.dp),
                            color = Color.DarkGray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}