package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.ui.MainViewModel
import com.example.ui.theme.ImmersiveBorder
import com.example.ui.theme.ImmersiveDarkCard
import com.example.ui.theme.ImmersiveDarkSurface
import com.example.ui.theme.ImmersiveDarkSurfaceVariant
import com.example.ui.theme.ImmersiveDeepNavy
import com.example.ui.theme.ImmersiveErrorRed
import com.example.ui.theme.ImmersiveGreenContainer
import com.example.ui.theme.ImmersiveIceBlue
import com.example.ui.theme.ImmersiveIceBlueLight
import com.example.ui.theme.ImmersiveNeonGreen
import com.example.ui.theme.ImmersiveTextMuted
import com.example.ui.theme.ImmersiveTextPrimary
import com.example.ui.theme.ImmersiveTextSecondary

@Composable
fun LiveVoiceModal(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isListening by viewModel.voiceManager.isListening.collectAsState()
    val isSpeaking by viewModel.voiceManager.isSpeaking.collectAsState()
    val spokenText by viewModel.voiceManager.spokenText.collectAsState()
    val audioLevel by viewModel.voiceManager.audioLevel.collectAsState()
    val voiceStatus by viewModel.voiceManager.voiceStatus.collectAsState()
    val lastAiVoiceReply by viewModel.lastAiVoiceReply.collectAsState()

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
            viewModel.startListeningForUserVoice()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.voiceManager.stopSpeaking()
            viewModel.voiceManager.stopListening()
        }
    }

    // Glowing animation transitions
    val infiniteTransition = rememberInfiniteTransition(label = "voice_orb_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isListening || isSpeaking) 1.22f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening || isSpeaking) 800 else 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val quickVoiceSuggestions = listOf(
        "Who sent me messages today?",
        "What's my favorite momo spot?",
        "Remember: I prefer meeting at 5 PM",
        "Ask me a question to know me better",
        "Explain your security shield"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(ImmersiveDeepNavy.copy(alpha = 0.96f))
                .testTag("live_voice_modal"),
            color = ImmersiveDeepNavy.copy(alpha = 0.96f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSpeaking) ImmersiveGreenContainer else ImmersiveDarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSpeaking) ImmersiveNeonGreen else ImmersiveBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSpeaking) ImmersiveNeonGreen else if (isListening) ImmersiveIceBlue else ImmersiveTextMuted)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSpeaking) "ANANTA TALKING (GEMINI)" else if (isListening) "LISTENING TO ANANTA" else "IDLE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSpeaking) ImmersiveNeonGreen else if (isListening) ImmersiveIceBlue else ImmersiveTextMuted
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ImmersiveDarkSurfaceVariant)
                            .border(1.dp, ImmersiveBorder, CircleShape)
                            .testTag("close_voice_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Voice Mode",
                            tint = ImmersiveTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Central Dynamic Visualizer Orb
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer pulsating glow ring
                    Box(
                        modifier = Modifier
                            .size(210.dp)
                            .scale(pulseScale + (audioLevel * 0.25f))
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = if (isSpeaking) {
                                        listOf(
                                            ImmersiveNeonGreen.copy(alpha = 0.35f),
                                            ImmersiveIceBlue.copy(alpha = 0.15f),
                                            Color.Transparent
                                        )
                                    } else if (isListening) {
                                        listOf(
                                            ImmersiveIceBlue.copy(alpha = 0.4f),
                                            ImmersiveIceBlueLight.copy(alpha = 0.2f),
                                            Color.Transparent
                                        )
                                    } else {
                                        listOf(
                                            ImmersiveIceBlue.copy(alpha = 0.15f),
                                            Color.Transparent
                                        )
                                    }
                                )
                            )
                    )

                    // Inner Core Orb
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = if (isSpeaking) {
                                        listOf(ImmersiveNeonGreen, ImmersiveIceBlue)
                                    } else {
                                        listOf(ImmersiveIceBlue, Color(0xFF6B8AFD))
                                    }
                                )
                            )
                            .border(
                                width = 3.dp,
                                color = if (isSpeaking) ImmersiveNeonGreen else ImmersiveIceBlueLight,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.AutoMirrored.Filled.VolumeUp else Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = ImmersiveDeepNavy,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }

                // Voice Subtitle / Live Transcript Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Virtual Ananta Voice Engine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextPrimary
                    )

                    Text(
                        text = voiceStatus ?: "Natural Gemini Voice • Roman Nepali / English",
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveIceBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    // Spoken by user text
                    if (spokenText.isNotBlank()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = ImmersiveDarkSurfaceVariant),
                            border = BorderStroke(1.dp, ImmersiveIceBlue.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "You said:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ImmersiveIceBlue
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "\"$spokenText\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ImmersiveTextPrimary
                                )
                            }
                        }
                    }

                    // AI's Voice Reply Bubble
                    if (lastAiVoiceReply.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ImmersiveDarkCard),
                            border = BorderStroke(1.dp, ImmersiveBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Virtual Ananta Reply:",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ImmersiveNeonGreen
                                    )
                                    IconButton(
                                        onClick = { viewModel.speakText(lastAiVoiceReply) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Replay voice",
                                            tint = ImmersiveIceBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lastAiVoiceReply,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ImmersiveTextPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Quick Voice Prompts
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Suggested Questions to Ask:",
                        style = MaterialTheme.typography.labelSmall,
                        color = ImmersiveTextMuted,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(quickVoiceSuggestions) { prompt ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = ImmersiveDarkSurfaceVariant,
                                border = BorderStroke(1.dp, ImmersiveBorder),
                                onClick = {
                                    viewModel.handleUserSpokenVoiceInput(prompt)
                                }
                            ) {
                                Text(
                                    text = prompt,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    fontSize = 12.sp,
                                    color = ImmersiveTextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bottom Call / Mic Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mute / Stop Speaking button
                    IconButton(
                        onClick = {
                            viewModel.stopSpeaking()
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(ImmersiveDarkSurfaceVariant)
                            .border(1.dp, ImmersiveBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MicOff,
                            contentDescription = "Stop Voice Audio",
                            tint = ImmersiveTextMuted
                        )
                    }

                    // Main Big Mic Trigger
                    Button(
                        onClick = {
                            if (!hasPermission) {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                if (isListening) {
                                    viewModel.voiceManager.stopListening()
                                } else {
                                    viewModel.startListeningForUserVoice()
                                }
                            }
                        },
                        modifier = Modifier
                            .height(64.dp)
                            .padding(horizontal = 8.dp)
                            .testTag("voice_talk_button"),
                        shape = RoundedCornerShape(32.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isListening) ImmersiveNeonGreen else ImmersiveIceBlue,
                            contentColor = ImmersiveDeepNavy
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isListening) "Listening (Tap to Stop)" else "Tap to Speak",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    // Proactive Random Question Trigger
                    IconButton(
                        onClick = {
                            viewModel.triggerProactiveInquiryWithVoice()
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(ImmersiveDarkSurfaceVariant)
                            .border(1.dp, ImmersiveBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Ask me a random question",
                            tint = ImmersiveIceBlue
                        )
                    }
                }
            }
        }
    }
}
