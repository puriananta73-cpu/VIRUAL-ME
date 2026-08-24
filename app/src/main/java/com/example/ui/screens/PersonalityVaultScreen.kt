package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ProactiveQuestionEntity
import com.example.data.model.UserMemoryEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.ImmersiveBorder
import com.example.ui.theme.ImmersiveDarkCard
import com.example.ui.theme.ImmersiveDarkSurface
import com.example.ui.theme.ImmersiveDarkSurfaceVariant
import com.example.ui.theme.ImmersiveDeepNavy
import com.example.ui.theme.ImmersiveGreenContainer
import com.example.ui.theme.ImmersiveIceBlue
import com.example.ui.theme.ImmersiveIceBlueLight
import com.example.ui.theme.ImmersiveNeonGreen
import com.example.ui.theme.ImmersiveTextMuted
import com.example.ui.theme.ImmersiveTextPrimary
import com.example.ui.theme.ImmersiveTextSecondary

val MEMORY_CATEGORIES = listOf(
    "All",
    "Food & Hangouts",
    "Schedule & Routine",
    "Tone & Slang",
    "Close Friends",
    "Academics",
    "Preferences"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalityVaultScreen(
    viewModel: MainViewModel,
    memories: List<UserMemoryEntity>,
    questions: List<ProactiveQuestionEntity>
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddMemoryDialog by remember { mutableStateOf(false) }

    val filteredMemories = if (selectedCategory == "All") {
        memories
    } else {
        memories.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    val unansweredQuestions = questions.filter { !it.isAnswered }
    val answeredQuestions = questions.filter { it.isAnswered }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "Personality & Memory Vault",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextPrimary
                    )
                    Text(
                        text = "Active learning feed and Ananta's knowledge baseline",
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveTextSecondary
                    )
                }
            }

            // Proactive Questioning (Active Learning) Section
            if (unansweredQuestions.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = ImmersiveIceBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Proactive Questions for Ananta (${unansweredQuestions.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary
                        )
                    }
                }

                items(unansweredQuestions, key = { it.id }) { q ->
                    ProactiveQuestionCard(
                        question = q,
                        onAnswer = { answer -> viewModel.answerQuestion(q.id, answer) }
                    )
                }
            }

            // Category Filter Bar
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ananta's Learned Facts (${filteredMemories.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(MEMORY_CATEGORIES) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersiveIceBlue,
                                    selectedLabelColor = ImmersiveDeepNavy,
                                    containerColor = ImmersiveDarkSurfaceVariant,
                                    labelColor = ImmersiveTextSecondary
                                ),
                                border = BorderStroke(1.dp, if (selectedCategory == cat) ImmersiveIceBlue else ImmersiveBorder)
                            )
                        }
                    }
                }
            }

            // Memory Cards
            if (filteredMemories.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ImmersiveDarkCard),
                        border = BorderStroke(1.dp, ImmersiveBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No memories in category '$selectedCategory'",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ImmersiveTextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredMemories, key = { it.id }) { memory ->
                    MemoryCard(
                        memory = memory,
                        onDelete = { viewModel.deleteMemory(memory.id) }
                    )
                }
            }

            // Completed Learning History
            if (answeredQuestions.isNotEmpty()) {
                item {
                    Text(
                        text = "Learned from Past Inquiries (${answeredQuestions.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextMuted,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(answeredQuestions, key = { it.id }) { q ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ImmersiveDarkCard,
                        border = BorderStroke(1.dp, ImmersiveBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = ImmersiveNeonGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = q.questionPrompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ImmersiveTextMuted
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Ananta's Answer: \"${q.anantaAnswer}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ImmersiveTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button to Add New Memory
        FloatingActionButton(
            onClick = { showAddMemoryDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_memory_fab"),
            containerColor = ImmersiveIceBlue,
            contentColor = ImmersiveDeepNavy,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Memory")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Memory", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showAddMemoryDialog) {
        AddMemoryDialog(
            onDismiss = { showAddMemoryDialog = false },
            onAdd = { category, fact, isPinned ->
                viewModel.addMemory(category, fact, isPinned)
                showAddMemoryDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProactiveQuestionCard(
    question: ProactiveQuestionEntity,
    onAnswer: (String) -> Unit
) {
    var customAnswer by remember { mutableStateOf("") }
    val suggestions = question.suggestedAnswers.split("|").filter { it.isNotBlank() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("proactive_question_card_${question.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = BorderStroke(1.5.dp, ImmersiveIceBlue.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ImmersiveDarkSurfaceVariant,
                    border = BorderStroke(1.dp, ImmersiveBorder)
                ) {
                    Text(
                        text = question.questionCategory,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveIceBlue
                    )
                }

                Text(
                    text = "Active Learning",
                    style = MaterialTheme.typography.labelSmall,
                    color = ImmersiveIceBlueLight
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = question.questionPrompt,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ImmersiveTextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Tap a suggested answer or write custom below:",
                style = MaterialTheme.typography.labelSmall,
                color = ImmersiveTextSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                suggestions.forEach { suggestion ->
                    SuggestionChip(
                        onClick = { onAnswer(suggestion) },
                        label = { Text(suggestion, fontSize = 11.sp, color = ImmersiveTextPrimary) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = ImmersiveDarkSurfaceVariant
                        ),
                        border = BorderStroke(1.dp, ImmersiveBorder)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customAnswer,
                    onValueChange = { customAnswer = it },
                    placeholder = { Text("Or type custom preference...", fontSize = 12.sp, color = ImmersiveTextMuted) },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ImmersiveTextPrimary,
                        unfocusedTextColor = ImmersiveTextPrimary,
                        focusedContainerColor = ImmersiveDarkSurface,
                        unfocusedContainerColor = ImmersiveDarkSurface,
                        focusedBorderColor = ImmersiveIceBlue,
                        unfocusedBorderColor = ImmersiveBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (customAnswer.isNotBlank()) {
                            onAnswer(customAnswer)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ImmersiveIceBlue,
                        contentColor = ImmersiveDeepNavy
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = customAnswer.isNotBlank()
                ) {
                    Text("Teach", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MemoryCard(
    memory: UserMemoryEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("memory_card_${memory.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = BorderStroke(1.dp, ImmersiveBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ImmersiveDarkSurfaceVariant,
                        border = BorderStroke(1.dp, ImmersiveBorder)
                    ) {
                        Text(
                            text = memory.category,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveIceBlue,
                            fontSize = 10.sp
                        )
                    }

                    if (memory.isPinned) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = ImmersiveIceBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = memory.fact,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ImmersiveTextPrimary
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete memory",
                    tint = ImmersiveTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AddMemoryDialog(
    onDismiss: () -> Unit,
    onAdd: (category: String, fact: String, isPinned: Boolean) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Food & Hangouts") }
    var factText by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }

    val categories = listOf(
        "Food & Hangouts",
        "Schedule & Routine",
        "Tone & Slang",
        "Close Friends",
        "Academics",
        "Preferences"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ImmersiveDarkCard,
        title = {
            Text(
                text = "Teach Virtual Ananta New Memory",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ImmersiveTextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Select Category:", style = MaterialTheme.typography.labelSmall, color = ImmersiveTextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ImmersiveIceBlue,
                                selectedLabelColor = ImmersiveDeepNavy,
                                containerColor = ImmersiveDarkSurfaceVariant,
                                labelColor = ImmersiveTextSecondary
                            ),
                            border = BorderStroke(1.dp, if (selectedCategory == cat) ImmersiveIceBlue else ImmersiveBorder)
                        )
                    }
                }

                OutlinedTextField(
                    value = factText,
                    onValueChange = { factText = it },
                    label = { Text("Memory / Preference Fact", color = ImmersiveIceBlue) },
                    placeholder = { Text("e.g., Prefers buff momo from Shandar Momo, texts after 6 PM...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ImmersiveTextPrimary,
                        unfocusedTextColor = ImmersiveTextPrimary,
                        focusedContainerColor = ImmersiveDarkSurface,
                        unfocusedContainerColor = ImmersiveDarkSurface,
                        focusedBorderColor = ImmersiveIceBlue,
                        unfocusedBorderColor = ImmersiveBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_memory_fact_input"),
                    maxLines = 4
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isPinned,
                        onCheckedChange = { isPinned = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ImmersiveIceBlue,
                            checkmarkColor = ImmersiveDeepNavy,
                            uncheckedColor = ImmersiveBorder
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pin as Core Memory", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(selectedCategory, factText, isPinned) },
                enabled = factText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ImmersiveIceBlue,
                    contentColor = ImmersiveDeepNavy
                ),
                modifier = Modifier.testTag("submit_add_memory_button")
            ) {
                Text("Save to Vault", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ImmersiveTextMuted)
            }
        }
    )
}

