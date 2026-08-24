package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.ProactiveQuestionEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.ImmersiveBorder
import com.example.ui.theme.ImmersiveDarkCard
import com.example.ui.theme.ImmersiveDarkSurface
import com.example.ui.theme.ImmersiveDarkSurfaceVariant
import com.example.ui.theme.ImmersiveDeepNavy
import com.example.ui.theme.ImmersiveIceBlue
import com.example.ui.theme.ImmersiveNeonGreen
import com.example.ui.theme.ImmersiveTextMuted
import com.example.ui.theme.ImmersiveTextPrimary
import com.example.ui.theme.ImmersiveTextSecondary

@Composable
fun ProactiveVoicePromptDialog(
    question: ProactiveQuestionEntity,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var customText by remember { mutableStateOf("") }
    val isListening by viewModel.voiceManager.isListening.collectAsState()
    val isSpeaking by viewModel.voiceManager.isSpeaking.collectAsState()
    val spokenText by viewModel.voiceManager.spokenText.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.voiceManager.startListening { voiceAnswer ->
                viewModel.answerProactivePromptByVoice(voiceAnswer)
            }
        }
    }

    val suggestions = remember(question.suggestedAnswers) {
        question.suggestedAnswers.split("|").filter { it.isNotBlank() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ImmersiveDarkCard,
        modifier = Modifier.testTag("proactive_voice_dialog"),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ImmersiveIceBlue.copy(alpha = 0.2f))
                            .border(1.dp, ImmersiveIceBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = ImmersiveIceBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Virtual Ananta Asks",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary
                        )
                        Text(
                            text = "Proactive Idle Learning • ${question.questionCategory}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImmersiveIceBlue
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = ImmersiveTextMuted
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Spoken Question Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ImmersiveDarkSurfaceVariant),
                    border = BorderStroke(1.dp, ImmersiveIceBlue.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = question.questionPrompt,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = ImmersiveTextPrimary
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.speakText(question.questionPrompt)
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Hear question",
                                tint = ImmersiveIceBlue
                            )
                        }
                    }
                }

                // Voice Response Section
                if (isListening) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ImmersiveDarkSurface,
                        border = BorderStroke(1.dp, ImmersiveNeonGreen)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(ImmersiveNeonGreen)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (spokenText.isNotBlank()) "Hearing: \"$spokenText\"..." else "Listening for your voice answer...",
                                style = MaterialTheme.typography.bodySmall,
                                color = ImmersiveNeonGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Suggested Answer Chips
                if (suggestions.isNotEmpty()) {
                    Column {
                        Text(
                            text = "Tap a Quick Answer:",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImmersiveTextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            suggestions.take(2).forEach { suggestion ->
                                SuggestionChip(
                                    onClick = {
                                        viewModel.answerProactivePromptByVoice(suggestion)
                                    },
                                    label = { Text(suggestion, fontSize = 11.sp, color = ImmersiveTextPrimary) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = ImmersiveDarkSurface
                                    ),
                                    border = BorderStroke(1.dp, ImmersiveBorder),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Custom typing / voice transcription text field
                OutlinedTextField(
                    value = customText,
                    onValueChange = { customText = it },
                    placeholder = { Text("Or type answer for Virtual Ananta...", fontSize = 12.sp, color = ImmersiveTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ImmersiveTextPrimary,
                        unfocusedTextColor = ImmersiveTextPrimary,
                        focusedContainerColor = ImmersiveDarkSurface,
                        unfocusedContainerColor = ImmersiveDarkSurface,
                        focusedBorderColor = ImmersiveIceBlue,
                        unfocusedBorderColor = ImmersiveBorder
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val hasAudioPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED

                                if (hasAudioPermission) {
                                    viewModel.voiceManager.startListening { voiceResult ->
                                        customText = voiceResult
                                    }
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Dictate",
                                tint = if (isListening) ImmersiveNeonGreen else ImmersiveIceBlue
                            )
                        }
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customText.isNotBlank()) {
                        viewModel.answerProactivePromptByVoice(customText)
                    }
                },
                enabled = customText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ImmersiveIceBlue,
                    contentColor = ImmersiveDeepNavy
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Teach Ananta", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Button(
                onClick = {
                    val hasAudioPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED

                    if (hasAudioPermission) {
                        viewModel.voiceManager.startListening { voiceAnswer ->
                            viewModel.answerProactivePromptByVoice(voiceAnswer)
                        }
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ImmersiveDarkSurfaceVariant,
                    contentColor = ImmersiveIceBlue
                ),
                border = BorderStroke(1.dp, ImmersiveIceBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Speak Answer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}
