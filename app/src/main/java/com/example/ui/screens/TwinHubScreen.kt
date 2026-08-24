package com.example.ui.screens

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.TwinChatEntity
import com.example.ui.AppNavTab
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

@Composable
fun TwinHubScreen(
    viewModel: MainViewModel,
    twinChats: List<TwinChatEntity>,
    memoryCount: Int,
    pendingDraftsCount: Int,
    securityCount: Int,
    unansweredQuestionsCount: Int
) {
    val context = LocalContext.current
    var inputMessage by remember { mutableStateOf("") }
    val chatListState = rememberLazyListState()
    val isListening by viewModel.voiceManager.isListening.collectAsState()
    val isSpeaking by viewModel.voiceManager.isSpeaking.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.voiceManager.startListening { voiceResult ->
                inputMessage = voiceResult
            }
        }
    }

    LaunchedEffect(twinChats.size) {
        if (twinChats.isNotEmpty()) {
            chatListState.animateScrollToItem(twinChats.size - 1)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        state = chatListState,
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Immersive AI Digital Twin Central Orb & Status
        item {
            TwinOrbVisualizer(
                memoryCount = memoryCount,
                pendingDraftsCount = pendingDraftsCount,
                securityCount = securityCount
            )
        }

        // 2. LIVE VOICE CALL CONVERSATION HERO CARD
        item {
            LiveVoiceHeroCard(
                onOpenLiveVoice = { viewModel.openLiveVoiceModal() },
                onTriggerRandomQuestion = { viewModel.triggerProactiveInquiryWithVoice() },
                isSpeaking = isSpeaking
            )
        }

        // 3. Proactive Learning Banner if pending
        if (unansweredQuestionsCount > 0) {
            item {
                ProactiveLearningAlertBanner(
                    unansweredCount = unansweredQuestionsCount,
                    onNavigateToVault = { viewModel.selectTab(AppNavTab.PERSONALITY_VAULT) }
                )
            }
        }

        // 4. Quick Capability Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ImmersiveMetricCard(
                    title = "Personality Vault",
                    subtitle = "$memoryCount rules & facts",
                    badge = "ACTIVE",
                    icon = Icons.Default.Lightbulb,
                    onClick = { viewModel.selectTab(AppNavTab.PERSONALITY_VAULT) },
                    modifier = Modifier.weight(1f)
                )
                ImmersiveMetricCard(
                    title = "Security Shield",
                    subtitle = "$securityCount threats blocked",
                    badge = "ARMED",
                    icon = Icons.Default.Security,
                    onClick = { viewModel.selectTab(AppNavTab.SECURITY_SHIELD) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 5. Live Sync Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(ImmersiveNeonGreen)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Direct Twin Console & Voice",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ImmersiveDarkSurfaceVariant,
                    border = BorderStroke(1.dp, ImmersiveBorder)
                ) {
                    Text(
                        text = "VOICE + CHAT READY",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveIceBlue,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // 6. Twin Chat Stream
        items(twinChats, key = { it.id }) { chat ->
            TwinChatBubble(
                chat = chat,
                onSpeakText = { textToSpeak -> viewModel.speakText(textToSpeak) }
            )
        }

        // 7. Quick Training Chips
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Quick Training & Voice Tests:",
                    style = MaterialTheme.typography.labelSmall,
                    color = ImmersiveTextMuted,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SuggestionChip(
                        onClick = {
                            viewModel.sendTwinChat("Remember: My favorite spot for chiya is Jhamsikhel Chiya Ghar", speakReply = true)
                        },
                        label = { Text("+ Save Chiya Spot", fontSize = 11.sp, color = ImmersiveIceBlue) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = ImmersiveDarkSurfaceVariant
                        ),
                        border = BorderStroke(1.dp, ImmersiveBorder)
                    )
                    SuggestionChip(
                        onClick = {
                            viewModel.triggerProactiveInquiryWithVoice()
                        },
                        label = { Text("🎲 Ask Me Something", fontSize = 11.sp, color = ImmersiveNeonGreen) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = ImmersiveDarkSurfaceVariant
                        ),
                        border = BorderStroke(1.dp, ImmersiveNeonGreen.copy(alpha = 0.5f))
                    )
                }
            }
        }

        // 8. Immersive Input Bar with Microphone & Voice Send
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("twin_chat_input_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ImmersiveDarkCard
                ),
                border = BorderStroke(1.dp, ImmersiveBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Voice Mic Button (Speech-to-Text Input)
                    IconButton(
                        onClick = {
                            val hasAudioPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED

                            if (hasAudioPermission) {
                                if (isListening) {
                                    viewModel.voiceManager.stopListening()
                                } else {
                                    viewModel.voiceManager.startListening { voiceResult ->
                                        inputMessage = voiceResult
                                    }
                                }
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isListening) ImmersiveNeonGreen else ImmersiveDarkSurfaceVariant)
                            .border(1.dp, if (isListening) ImmersiveNeonGreen else ImmersiveBorder, CircleShape)
                            .testTag("chat_mic_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Dictate",
                            tint = if (isListening) ImmersiveDeepNavy else ImmersiveIceBlue
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedTextField(
                        value = inputMessage,
                        onValueChange = { inputMessage = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("twin_chat_input_field"),
                        placeholder = {
                            Text(
                                if (isListening) "Listening... speak now" else "Talk, teach fact, or tap mic...",
                                fontSize = 13.sp,
                                color = if (isListening) ImmersiveNeonGreen else ImmersiveTextMuted
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ImmersiveTextPrimary,
                            unfocusedTextColor = ImmersiveTextPrimary,
                            focusedContainerColor = ImmersiveDarkSurface,
                            unfocusedContainerColor = ImmersiveDarkSurface,
                            unfocusedBorderColor = if (isListening) ImmersiveNeonGreen else ImmersiveBorder,
                            focusedBorderColor = ImmersiveIceBlue
                        ),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            if (inputMessage.isNotBlank()) {
                                val msg = inputMessage
                                inputMessage = ""
                                viewModel.sendTwinChat(msg, speakReply = true)
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(ImmersiveIceBlue)
                            .testTag("send_twin_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message to Virtual Ananta",
                            tint = ImmersiveDeepNavy
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveVoiceHeroCard(
    onOpenLiveVoice: () -> Unit,
    onTriggerRandomQuestion: () -> Unit,
    isSpeaking: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_voice_hero_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = BorderStroke(1.dp, ImmersiveIceBlue.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ImmersiveGreenContainer)
                            .border(1.dp, ImmersiveNeonGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = null,
                            tint = ImmersiveNeonGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Talk with Virtual Ananta",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary
                        )
                        Text(
                            text = "Full Voice-to-Voice • Natural Gemini Tone",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImmersiveIceBlue
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ImmersiveGreenContainer
                ) {
                    Text(
                        text = if (isSpeaking) "SPEAKING" else "VOICE READY",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveNeonGreen,
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Hold a real-time hands-free voice conversation. Virtual Ananta speaks in Roman Nepali & English, answers questions, learns your habits, and asks you proactive random questions!",
                style = MaterialTheme.typography.bodySmall,
                color = ImmersiveTextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenLiveVoice,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("start_live_voice_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ImmersiveIceBlue,
                        contentColor = ImmersiveDeepNavy
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Voice Talk", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                OutlinedButton(
                    onClick = onTriggerRandomQuestion,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ImmersiveBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ImmersiveTextPrimary
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = ImmersiveIceBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Random Question", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun TwinOrbVisualizer(
    memoryCount: Int,
    pendingDraftsCount: Int,
    securityCount: Int
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("twin_status_hero_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = BorderStroke(1.dp, ImmersiveBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Central Glowing Orb
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ImmersiveIceBlue.copy(alpha = 0.25f),
                                ImmersiveDarkSurfaceVariant.copy(alpha = 0.5f),
                                Color.Transparent
                            )
                        )
                    )
                    .border(1.5.dp, ImmersiveIceBlue.copy(alpha = 0.4f * pulseScale), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Inner solid circle
                Box(
                    modifier = Modifier
                        .size(105.dp)
                        .clip(CircleShape)
                        .background(ImmersiveDarkSurface)
                        .border(1.dp, ImmersiveIceBlueLight.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    // Pulsing animated equalizer waveform
                    PulsingWaveformBars()
                }

                // Status pill overlay
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ImmersiveIceBlueLight,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                ) {
                    Text(
                        text = "DIGITAL TWIN",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = ImmersiveDeepNavy,
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Virtual Ananta",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ImmersiveTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Fluent in Roman Nepali, English, Voice Conversations, and safe phone assistance.",
                style = MaterialTheme.typography.bodySmall,
                color = ImmersiveTextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Status Ticker Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ImmersiveDarkSurface)
                    .border(1.dp, ImmersiveBorder, RoundedCornerShape(16.dp))
                    .padding(vertical = 12.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImmersiveStatItem(label = "Learned Rules", value = "$memoryCount")
                Box(
                    modifier = Modifier
                        .height(24.dp)
                        .width(1.dp)
                        .background(ImmersiveBorder)
                )
                ImmersiveStatItem(label = "Pending Drafts", value = "$pendingDraftsCount")
                Box(
                    modifier = Modifier
                        .height(24.dp)
                        .width(1.dp)
                        .background(ImmersiveBorder)
                )
                ImmersiveStatItem(label = "Threats Blocked", value = "$securityCount")
            }
        }
    }
}

@Composable
fun PulsingWaveformBars() {
    val infiniteTransition = rememberInfiniteTransition(label = "bars")
    val h1 by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h1"
    )
    val h2 by infiniteTransition.animateFloat(
        initialValue = 20f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h2"
    )
    val h3 by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = 32f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h3"
    )
    val h4 by infiniteTransition.animateFloat(
        initialValue = 26f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(550, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h4"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(4.dp).height(h1.dp).clip(CircleShape).background(ImmersiveIceBlue))
        Box(modifier = Modifier.width(4.dp).height(h2.dp).clip(CircleShape).background(ImmersiveIceBlueLight))
        Box(modifier = Modifier.width(4.dp).height(h3.dp).clip(CircleShape).background(ImmersiveNeonGreen))
        Box(modifier = Modifier.width(4.dp).height(h4.dp).clip(CircleShape).background(ImmersiveIceBlue))
    }
}

@Composable
fun ImmersiveMetricCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = BorderStroke(1.dp, ImmersiveBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ImmersiveDarkSurfaceVariant)
                        .border(1.dp, ImmersiveBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ImmersiveIceBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ImmersiveGreenContainer
                ) {
                    Text(
                        text = badge,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveNeonGreen,
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ImmersiveTextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ImmersiveTextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun ImmersiveStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ImmersiveIceBlue
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = ImmersiveTextMuted
        )
    }
}

@Composable
fun ProactiveLearningAlertBanner(
    unansweredCount: Int,
    onNavigateToVault: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("proactive_learning_alert_banner"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = BorderStroke(1.dp, ImmersiveBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ImmersiveGreenContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = ImmersiveNeonGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Personality Question ($unansweredCount pending)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextPrimary
                    )
                    Text(
                        text = "Help your twin answer more accurately",
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Button(
                onClick = onNavigateToVault,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ImmersiveIceBlue,
                    contentColor = ImmersiveDeepNavy
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text("Answer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TwinChatBubble(
    chat: TwinChatEntity,
    onSpeakText: (String) -> Unit
) {
    val isAnanta = chat.senderRole == "ANANTA"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isAnanta) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp, end = 4.dp)
        ) {
            Text(
                text = if (isAnanta) "Ananta (You)" else "Virtual Ananta",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = if (isAnanta) ImmersiveIceBlue else ImmersiveTextMuted,
                fontSize = 11.sp
            )
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isAnanta) 18.dp else 4.dp,
                bottomEnd = if (isAnanta) 4.dp else 18.dp
            ),
            color = if (isAnanta) ImmersiveIceBlue else ImmersiveDarkCard,
            border = if (isAnanta) null else BorderStroke(1.dp, ImmersiveBorder),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = chat.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isAnanta) ImmersiveDeepNavy else ImmersiveTextPrimary,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )

                    // Speak Audio Button for Virtual Ananta responses
                    if (!isAnanta) {
                        IconButton(
                            onClick = { onSpeakText(chat.content) },
                            modifier = Modifier
                                .size(28.dp)
                                .padding(start = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak this message",
                                tint = ImmersiveIceBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (chat.toolData.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isAnanta) ImmersiveIceBlueLight.copy(alpha = 0.5f) else ImmersiveDarkSurface,
                        border = BorderStroke(1.dp, if (isAnanta) Color.Transparent else ImmersiveBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = if (isAnanta) ImmersiveDeepNavy else ImmersiveNeonGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = chat.toolData,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = if (isAnanta) ImmersiveDeepNavy else ImmersiveTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
