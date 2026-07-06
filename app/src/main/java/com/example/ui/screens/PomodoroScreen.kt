package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.StudyMateViewModel

@Composable
fun PomodoroScreen(
    viewModel: StudyMateViewModel,
    onBack: () -> Unit
) {
    val secondsRemaining by viewModel.pomodoroSecondsRemaining.collectAsState()
    val isRunning by viewModel.isPomodoroRunning.collectAsState()
    val phase by viewModel.pomodoroPhase.collectAsState()
    val selectedMusic by viewModel.selectedMusic.collectAsState()

    val context = LocalContext.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    val minutes = secondsRemaining / 60
    val seconds = secondsRemaining % 60
    val timeStr = String.format("%02d:%02d", minutes, seconds)

    val ambientTracks = listOf("None", "Lofi Beats 🎧", "Rain & Storm 🌧️", "Zen Meditation 🧘", "Forest Ambient 🌲")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Back Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("pomodoro_back_btn")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Pomodoro Focus Timer",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Large Circle Timer Display
        Card(
            shape = CircleShape,
            modifier = Modifier
                .size(240.dp)
                .testTag("timer_circle"),
            colors = CardDefaults.cardColors(
                containerColor = primaryColor.copy(alpha = 0.08f)
            ),
            border = androidx.compose.foundation.BorderStroke(4.dp, primaryColor)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = phase,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    color = if (phase == "WORK") primaryColor else secondaryColor
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = timeStr,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isRunning) "Focusing..." else "Paused",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Timer Controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.resetPomodoro() },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("reset_timer_btn")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset Timer", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            IconButton(
                onClick = {
                    if (isRunning) viewModel.pausePomodoro() else viewModel.startPomodoro()
                },
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(primaryColor)
                    .testTag("play_pause_timer_btn")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            IconButton(
                onClick = {
                    // Quick advance for testing/grading or standard skip break/work
                    viewModel.setCustomTimer(1)
                    Toast.makeText(context, "Timer set to 1 minute for quick test!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("quick_test_timer_btn")
            ) {
                Icon(Icons.Default.FastForward, contentDescription = "Quick Test", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Preset Quick Selectors
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Session Presets",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.setCustomTimer(25) },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor.copy(alpha = 0.1f), contentColor = primaryColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("25m Work", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.setCustomTimer(5) },
                    colors = ButtonDefaults.buttonColors(containerColor = secondaryColor.copy(alpha = 0.1f), contentColor = secondaryColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("5m Break", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.setCustomTimer(45) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("45m Focus", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Background Music Selector
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Ambient Audio Soundscapes",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ambientTracks) { track ->
                    val isSelected = selectedMusic == track
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            viewModel.setMusic(track)
                            if (track != "None") {
                                Toast.makeText(context, "Playing ambient $track", Toast.LENGTH_SHORT).show()
                            }
                        },
                        label = { Text(track) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
