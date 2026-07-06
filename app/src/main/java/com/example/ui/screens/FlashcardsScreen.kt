package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FlashcardEntity
import com.example.ui.viewmodel.StudyMateViewModel

@Composable
fun FlashcardsScreen(
    viewModel: StudyMateViewModel,
    onBack: () -> Unit
) {
    val flashcards by viewModel.flashcards.collectAsState()
    val unlearned by viewModel.unlearnedFlashcards.collectAsState()

    var showAddCardDialog by remember { mutableStateOf(false) }
    var currentReviewIndex by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var isReviewMode by remember { mutableStateOf(false) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("flashcard_back_btn")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Spaced Repetition Flashcards",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            IconButton(onClick = { showAddCardDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Card", tint = primaryColor)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress bar overview
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total Cards", style = MaterialTheme.typography.bodySmall)
                    Text("${flashcards.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Remaining Review", style = MaterialTheme.typography.bodySmall)
                    Text("${unlearned.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = primaryColor)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (flashcards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No flashcards created yet.")
                    Button(onClick = { showAddCardDialog = true }) {
                        Text("Create your first card")
                    }
                }
            }
            return
        }

        if (isReviewMode) {
            // Review Session UI
            val activeList = unlearned
            if (currentReviewIndex >= activeList.size) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color(0xFF10B981))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Congratulations! Review Session Complete! 🎉", fontWeight = FontWeight.Bold)
                        Button(onClick = {
                            isReviewMode = false
                            currentReviewIndex = 0
                        }) {
                            Text("Back to Deck List")
                        }
                    }
                }
            } else {
                val currentCard = activeList[currentReviewIndex]

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Card ${currentReviewIndex + 1} of ${activeList.size}", style = MaterialTheme.typography.labelSmall)
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Flipped card body
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(240.dp)
                            .clickable { isFlipped = !isFlipped }
                            .testTag("flashcard_body"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isFlipped) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isFlipped) currentCard.back else currentCard.front,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 28.sp
                                ),
                                color = if (isFlipped) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Tap card to flip and view the answer", style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(32.dp))

                    // Learned or Needs Review Actions
                    if (isFlipped) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.markFlashcardLearned(currentCard, false)
                                    isFlipped = false
                                    if (currentReviewIndex < activeList.size - 1) {
                                        currentReviewIndex += 1
                                    } else {
                                        currentReviewIndex = activeList.size
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Again ❌")
                            }

                            Button(
                                onClick = {
                                    viewModel.markFlashcardLearned(currentCard, true)
                                    isFlipped = false
                                    if (currentReviewIndex < activeList.size - 1) {
                                        currentReviewIndex += 1
                                    } else {
                                        currentReviewIndex = activeList.size
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Got it! ✅")
                            }
                        }
                    }
                }
            }
        } else {
            // Deck list view
            Text(
                text = "Flashcard Decks",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (unlearned.isNotEmpty()) {
                Button(
                    onClick = {
                        isReviewMode = true
                        currentReviewIndex = 0
                        isFlipped = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text("Start Review Session (${unlearned.size} Cards)", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(flashcards) { card ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Q: ${card.front}",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "A: ${card.back}",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1
                                )
                            }

                            Row {
                                Icon(
                                    imageVector = if (card.isLearned) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (card.isLearned) Color(0xFF10B981) else MaterialTheme.colorScheme.outline
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.clickable { viewModel.deleteFlashcard(card) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Flashcard Dialog
    if (showAddCardDialog) {
        var frontText by remember { mutableStateOf("") }
        var backText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddCardDialog = false },
            title = { Text("Create Flashcard", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = frontText,
                        onValueChange = { frontText = it },
                        label = { Text("Question / Term (Front)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = backText,
                        onValueChange = { backText = it },
                        label = { Text("Answer / Definition (Back)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (frontText.isNotEmpty() && backText.isNotEmpty()) {
                        viewModel.addFlashcard(frontText, backText)
                    }
                    showAddCardDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCardDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
