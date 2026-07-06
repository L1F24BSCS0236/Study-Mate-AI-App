package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.PlannerTaskEntity
import com.example.data.model.SubjectEntity
import com.example.ui.viewmodel.StudyMateViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: StudyMateViewModel,
    onNavigateToTab: (Int) -> Unit
) {
    val session by viewModel.userSession.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val quote by viewModel.motivationalQuote.collectAsState()

    var activeSubScreen by remember { mutableStateOf("NONE") } // "NONE", "POMODORO", "ATTENDANCE", "CGPA", "FLASHCARDS", "QUIZ"

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val accentColor = MaterialTheme.colorScheme.tertiary

    if (activeSubScreen != "NONE") {
        Box(modifier = Modifier.fillMaxSize()) {
            when (activeSubScreen) {
                "POMODORO" -> PomodoroScreen(viewModel) { activeSubScreen = "NONE" }
                "ATTENDANCE" -> AttendanceScreen(viewModel) { activeSubScreen = "NONE" }
                "CGPA" -> CgpaScreen(viewModel) { activeSubScreen = "NONE" }
                "FLASHCARDS" -> FlashcardsScreen(viewModel) { activeSubScreen = "NONE" }
                "QUIZ" -> QuizScreen(viewModel) { activeSubScreen = "NONE" }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("home_screen_column"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Header Block
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Hello, ${session.name}! 👋",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Let's make today productive.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
                
                // Profile avatar with fallback initials
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(primaryColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (session.profilePicUrl.isNotEmpty()) {
                        AsyncImage(
                            model = session.profilePicUrl,
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = session.name.take(2).uppercase(),
                            color = primaryColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        // Gamification / Productivity Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = primaryColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "STUDY RANK: LEVEL ${1 + session.xpPoints / 100}",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "Productivity Hub",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatItem(
                            icon = Icons.Default.LocalFireDepartment,
                            label = "Study Streak",
                            value = "${session.studyStreak} Days",
                            color = accentColor
                        )
                        StatItem(
                            icon = Icons.Default.Timeline,
                            label = "Total Hours",
                            value = String.format("%.1f hrs", session.totalStudyHours),
                            color = secondaryColor
                        )
                        StatItem(
                            icon = Icons.Default.Star,
                            label = "Total XP",
                            value = "${session.xpPoints} XP",
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress bar for Level up
                    val progress = (session.xpPoints % 100) / 100f
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Next Level",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "${session.xpPoints % 100}/100 XP",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = progress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = secondaryColor,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                    }
                }
            }
        }

        // Quick Actions Panels
        item {
            Column {
                Text(
                    text = "Quick Tools",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionBtn(
                        icon = Icons.Outlined.Timer,
                        label = "Pomodoro",
                        backgroundColor = primaryColor.copy(alpha = 0.1f),
                        iconColor = primaryColor,
                        modifier = Modifier.weight(1f)
                    ) { activeSubScreen = "POMODORO" }

                    QuickActionBtn(
                        icon = Icons.Default.AssignmentTurnedIn,
                        label = "Attendance",
                        backgroundColor = secondaryColor.copy(alpha = 0.1f),
                        iconColor = secondaryColor,
                        modifier = Modifier.weight(1f)
                    ) { activeSubScreen = "ATTENDANCE" }

                    QuickActionBtn(
                        icon = Icons.Default.Calculate,
                        label = "CGPA Calc",
                        backgroundColor = accentColor.copy(alpha = 0.1f),
                        iconColor = accentColor,
                        modifier = Modifier.weight(1f)
                    ) { activeSubScreen = "CGPA" }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionBtn(
                        icon = Icons.Default.Style,
                        label = "Flashcards",
                        backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                        iconColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    ) { activeSubScreen = "FLASHCARDS" }

                    QuickActionBtn(
                        icon = Icons.Default.Psychology,
                        label = "AI Quiz",
                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        iconColor = primaryColor,
                        modifier = Modifier.weight(1f)
                    ) { activeSubScreen = "QUIZ" }
                }
            }
        }

        // Motivational Quote Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FormatQuote,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = quote,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Pending Tasks
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pending Tasks",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "View Planner",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = primaryColor,
                    modifier = Modifier.clickable { onNavigateToTab(1) } // Navigate to Planner tab
                )
            }
        }

        val pendingTasks = tasks.filter { !it.isCompleted }
        if (pendingTasks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No pending tasks! All caught up! 🎯",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            items(pendingTasks.take(3)) { task ->
                TaskRowItem(task, subjects) {
                    viewModel.toggleTaskCompleted(task)
                }
            }
        }

        // Beautiful Canvas Chart Visualizing Student Attendance
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Attendance Summary",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (subjects.isEmpty()) {
                        Text(
                            text = "Add subjects in Attendance Tracker to generate analytics.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                        )
                    } else {
                        // Custom Canvas Chart
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val width = size.width
                                val height = size.height
                                val spacing = width / (subjects.size + 1)
                                
                                // Draw baseline
                                drawLine(
                                    color = Color.LightGray,
                                    start = Offset(0f, height - 20.dp.toPx()),
                                    end = Offset(width, height - 20.dp.toPx()),
                                    strokeWidth = 1.dp.toPx()
                                )

                                subjects.forEachIndexed { index, subject ->
                                    val x = spacing * (index + 1)
                                    val attendanceRatio = if (subject.totalClasses > 0) subject.attendedClasses.toFloat() / subject.totalClasses else 0f
                                    val barHeight = (height - 40.dp.toPx()) * attendanceRatio
                                    val y = (height - 20.dp.toPx()) - barHeight

                                    // Draw bar
                                    val barColor = try {
                                        Color(android.graphics.Color.parseColor(subject.colorHex))
                                    } catch (e: Exception) {
                                        Color(0xFF4F46E5)
                                    }

                                    drawRoundRect(
                                        color = barColor,
                                        topLeft = Offset(x - 12.dp.toPx(), y),
                                        size = androidx.compose.ui.geometry.Size(24.dp.toPx(), barHeight),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            subjects.forEach { subj ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val dotColor = try {
                                        Color(android.graphics.Color.parseColor(subj.colorHex))
                                    } catch (e: Exception) {
                                        Color(0xFF4F46E5)
                                    }
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = subj.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun StatItem(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp
        )
    }
}

@Composable
fun QuickActionBtn(
    icon: ImageVector,
    label: String,
    backgroundColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor, contentColor = MaterialTheme.colorScheme.onSurface),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
            .height(52.dp)
            .testTag("quick_action_${label.lowercase().replace(" ", "_")}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TaskRowItem(
    task: PlannerTaskEntity,
    subjects: List<SubjectEntity>,
    onCompleteToggle: () -> Unit
) {
    val subject = subjects.find { it.id == task.subjectId }
    val subjectColor = if (subject != null) {
        try {
            Color(android.graphics.Color.parseColor(subject.colorHex))
        } catch (e: Exception) {
            MaterialTheme.colorScheme.primary
        }
    } else {
        MaterialTheme.colorScheme.secondary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_row_${task.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Task type indicator dot
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(subjectColor)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.description.isNotEmpty()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Show formatted date
                val dateStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(task.dueDate))
                Text(
                    text = "Due: $dateStr",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                )
            }

            IconButton(
                onClick = onCompleteToggle,
                modifier = Modifier.testTag("complete_checkbox_${task.id}")
            ) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Complete task",
                    tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}
