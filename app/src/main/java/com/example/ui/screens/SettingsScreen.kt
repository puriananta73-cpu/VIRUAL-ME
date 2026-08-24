package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun SettingsScreen() {
    var selectedTone by remember { mutableStateOf("Casual Roman Nepali") }
    var autoReplyEnabled by remember { mutableStateOf(true) }
    var firstMessageDisclosure by remember { mutableStateOf(true) }
    var strictGroupChatPolicy by remember { mutableStateOf(true) }
    var lowConfidencePause by remember { mutableStateOf(true) }

    val tones = listOf("Casual Roman Nepali", "Balanced Code-Switch", "Polite Nepali")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Twin Settings & Diagnostics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ImmersiveTextPrimary
                )
                Text(
                    text = "Configure persona tone, safety rules, and AI parameters",
                    style = MaterialTheme.typography.bodySmall,
                    color = ImmersiveTextSecondary
                )
            }
        }

        // Profile Identity Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("twin_identity_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ImmersiveDarkCard),
                border = BorderStroke(1.dp, ImmersiveBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(ImmersiveDarkSurfaceVariant)
                            .border(1.5.dp, ImmersiveIceBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = ImmersiveIceBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Ananta (Real Owner)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary
                        )
                        Text(
                            text = "puriananta73@gmail.com",
                            style = MaterialTheme.typography.bodySmall,
                            color = ImmersiveIceBlue
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Digital Twin: VIRTUAL ANANTA v2.4",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImmersiveTextMuted
                        )
                    }
                }
            }
        }

        // Tone & Personality Selection
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ImmersiveDarkCard),
                border = BorderStroke(1.dp, ImmersiveBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = ImmersiveIceBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Preferred Language & Tone",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary
                        )
                    }

                    Text(
                        text = "Controls the linguistic balance between Roman Nepali, conversational English, and Kathmandu slang.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveTextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tones.forEach { tone ->
                            FilterChip(
                                selected = selectedTone == tone,
                                onClick = { selectedTone = tone },
                                label = { Text(tone, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersiveIceBlue,
                                    selectedLabelColor = ImmersiveDeepNavy,
                                    containerColor = ImmersiveDarkSurfaceVariant,
                                    labelColor = ImmersiveTextSecondary
                                ),
                                border = BorderStroke(1.dp, if (selectedTone == tone) ImmersiveIceBlue else ImmersiveBorder),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Safety Switches
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ImmersiveDarkCard),
                border = BorderStroke(1.dp, ImmersiveBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Autonomous Messaging Policies",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextPrimary
                    )

                    SettingToggleRow(
                        title = "Master Auto-Responder",
                        description = "Allow Virtual Ananta to process and respond to direct chats.",
                        checked = autoReplyEnabled,
                        onCheckedChange = { autoReplyEnabled = it }
                    )

                    SettingToggleRow(
                        title = "First Message Rule Disclosure",
                        description = "State 'Hey! Virtual Ananta ho hai (Ananta's AI clone)...' upfront on new chats.",
                        checked = firstMessageDisclosure,
                        onCheckedChange = { firstMessageDisclosure = it }
                    )

                    SettingToggleRow(
                        title = "Strict Group Chat Anti-Spam",
                        description = "Never reply in groups unless Ananta is directly mentioned (@Ananta).",
                        checked = strictGroupChatPolicy,
                        onCheckedChange = { strictGroupChatPolicy = it }
                    )

                    SettingToggleRow(
                        title = "Low-Confidence Pause & Approval",
                        description = "Draft reply and ask Ananta for permission on sensitive/academic queries.",
                        checked = lowConfidencePause,
                        onCheckedChange = { lowConfidencePause = it }
                    )
                }
            }
        }

        // AI Engine & Gemini API Diagnostics
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ImmersiveDarkCard),
                border = BorderStroke(1.dp, ImmersiveBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Api,
                            contentDescription = null,
                            tint = ImmersiveIceBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Engine Diagnostics",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ImmersiveDarkSurface,
                        border = BorderStroke(1.dp, ImmersiveBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DiagRow("Active AI Model", "gemini-3.5-flash")
                            DiagRow("Context Mode", "Roman Nepali + Code-Switching")
                            DiagRow("Tool Triggers", "search_web, reply_chat, prompt_ananta")
                            DiagRow("Local Fallback Engine", "Deterministic Smart Matcher")
                            DiagRow("Security Isolation", "Zero OTP / Financial Barrier Active")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ImmersiveTextPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = ImmersiveTextSecondary,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ImmersiveDeepNavy,
                checkedTrackColor = ImmersiveIceBlue,
                uncheckedThumbColor = ImmersiveTextMuted,
                uncheckedTrackColor = ImmersiveDarkSurfaceVariant,
                uncheckedBorderColor = ImmersiveBorder
            )
        )
    }
}

@Composable
fun DiagRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ImmersiveTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = ImmersiveIceBlue
        )
    }
}

