package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.PersonalityVaultScreen
import com.example.ui.screens.SecurityShieldScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartInboxScreen
import com.example.ui.screens.TwinHubScreen
import com.example.ui.theme.ImmersiveBorder
import com.example.ui.theme.ImmersiveBorderMuted
import com.example.ui.theme.ImmersiveDarkBg
import com.example.ui.theme.ImmersiveDarkSurface
import com.example.ui.theme.ImmersiveIceBlue
import com.example.ui.theme.ImmersiveNavBg
import com.example.ui.theme.ImmersiveNeonGreen
import com.example.ui.theme.ImmersiveTextMuted
import com.example.ui.theme.ImmersiveTextPrimary
import com.example.ui.theme.ImmersiveTextSecondary

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val allMemories by viewModel.allMemories.collectAsStateWithLifecycle()
    val allMessages by viewModel.allMessages.collectAsStateWithLifecycle()
    val pendingDrafts by viewModel.pendingDrafts.collectAsStateWithLifecycle()
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
    val unansweredQuestions by viewModel.unansweredQuestions.collectAsStateWithLifecycle()
    val securityEvents by viewModel.securityEvents.collectAsStateWithLifecycle()
    val twinChats by viewModel.twinChats.collectAsStateWithLifecycle()
    val memoryCount by viewModel.memoryCount.collectAsStateWithLifecycle()
    val securityBlockedCount by viewModel.securityBlockedCount.collectAsStateWithLifecycle()
    val notification by viewModel.notification.collectAsStateWithLifecycle()
    val isLiveVoiceModalOpen by viewModel.isLiveVoiceModalOpen.collectAsStateWithLifecycle()
    val activeProactivePrompt by viewModel.activeProactivePrompt.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(notification) {
        notification?.let {
            snackbarHostState.showSnackbar("${it.title}: ${it.message}")
            viewModel.clearNotification()
        }
    }

    // Live Voice Modal Dialog
    if (isLiveVoiceModalOpen) {
        com.example.ui.components.LiveVoiceModal(
            viewModel = viewModel,
            onDismiss = { viewModel.closeLiveVoiceModal() }
        )
    }

    // Proactive Idle Prompt Dialog (Random time voice inquiry)
    activeProactivePrompt?.let { promptQuestion ->
        com.example.ui.components.ProactiveVoicePromptDialog(
            question = promptQuestion,
            viewModel = viewModel,
            onDismiss = { viewModel.dismissProactivePrompt() }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // Immersive UI Custom Header Bar
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Virtual Ananta",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp,
                            color = ImmersiveTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ImmersiveNeonGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Digital Twin Active",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = ImmersiveIceBlue,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Quick Voice Call action button
                        Surface(
                            shape = CircleShape,
                            color = ImmersiveDarkSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveIceBlue),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { viewModel.openLiveVoiceModal() }
                                .testTag("topbar_voice_call_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Psychology,
                                    contentDescription = "Live Voice",
                                    tint = ImmersiveIceBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Talk",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ImmersiveIceBlue
                                )
                            }
                        }

                        // User Profile Avatar (Ananta "A")
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ImmersiveBorder)
                                .border(1.dp, ImmersiveBorderMuted, CircleShape)
                                .clickable { viewModel.selectTab(AppNavTab.SETTINGS) }
                                .testTag("ananta_profile_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "A",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = ImmersiveNavBg,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveBorder)
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp
                ) {
                    // Tab 1: Twin Hub
                    NavigationBarItem(
                        selected = currentTab == AppNavTab.TWIN_HUB,
                        onClick = { viewModel.selectTab(AppNavTab.TWIN_HUB) },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppNavTab.TWIN_HUB) Icons.Filled.Psychology else Icons.Outlined.Psychology,
                                contentDescription = "Twin Hub"
                            )
                        },
                        label = { Text("Home", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ImmersiveIceBlue,
                            selectedTextColor = ImmersiveIceBlue,
                            indicatorColor = ImmersiveBorder.copy(alpha = 0.6f),
                            unselectedIconColor = ImmersiveTextMuted,
                            unselectedTextColor = ImmersiveTextMuted
                        ),
                        modifier = Modifier.testTag("nav_twin_hub")
                    )

                    // Tab 2: Smart Inbox with Pending Drafts badge
                    NavigationBarItem(
                        selected = currentTab == AppNavTab.SMART_INBOX,
                        onClick = { viewModel.selectTab(AppNavTab.SMART_INBOX) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (pendingDrafts.isNotEmpty()) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ) {
                                            Text("${pendingDrafts.size}", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (currentTab == AppNavTab.SMART_INBOX) Icons.Filled.Forum else Icons.Outlined.Forum,
                                    contentDescription = "Smart Inbox"
                                )
                            }
                        },
                        label = { Text("Inbox", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ImmersiveIceBlue,
                            selectedTextColor = ImmersiveIceBlue,
                            indicatorColor = ImmersiveBorder.copy(alpha = 0.6f),
                            unselectedIconColor = ImmersiveTextMuted,
                            unselectedTextColor = ImmersiveTextMuted
                        ),
                        modifier = Modifier.testTag("nav_smart_inbox")
                    )

                    // Tab 3: Personality Vault
                    NavigationBarItem(
                        selected = currentTab == AppNavTab.PERSONALITY_VAULT,
                        onClick = { viewModel.selectTab(AppNavTab.PERSONALITY_VAULT) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (unansweredQuestions.isNotEmpty()) {
                                        Badge(
                                            containerColor = ImmersiveNeonGreen,
                                            contentColor = Color.Black
                                        ) {
                                            Text("${unansweredQuestions.size}", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (currentTab == AppNavTab.PERSONALITY_VAULT) Icons.Filled.Lightbulb else Icons.Outlined.Lightbulb,
                                    contentDescription = "Personality Vault"
                                )
                            }
                        },
                        label = { Text("Memories", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ImmersiveIceBlue,
                            selectedTextColor = ImmersiveIceBlue,
                            indicatorColor = ImmersiveBorder.copy(alpha = 0.6f),
                            unselectedIconColor = ImmersiveTextMuted,
                            unselectedTextColor = ImmersiveTextMuted
                        ),
                        modifier = Modifier.testTag("nav_personality_vault")
                    )

                    // Tab 4: Security Shield
                    NavigationBarItem(
                        selected = currentTab == AppNavTab.SECURITY_SHIELD,
                        onClick = { viewModel.selectTab(AppNavTab.SECURITY_SHIELD) },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppNavTab.SECURITY_SHIELD) Icons.Filled.Shield else Icons.Outlined.Security,
                                contentDescription = "Security Shield"
                            )
                        },
                        label = { Text("Shield", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ImmersiveIceBlue,
                            selectedTextColor = ImmersiveIceBlue,
                            indicatorColor = ImmersiveBorder.copy(alpha = 0.6f),
                            unselectedIconColor = ImmersiveTextMuted,
                            unselectedTextColor = ImmersiveTextMuted
                        ),
                        modifier = Modifier.testTag("nav_security_shield")
                    )

                    // Tab 5: Settings
                    NavigationBarItem(
                        selected = currentTab == AppNavTab.SETTINGS,
                        onClick = { viewModel.selectTab(AppNavTab.SETTINGS) },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppNavTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = "Settings"
                            )
                        },
                        label = { Text("Settings", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ImmersiveIceBlue,
                            selectedTextColor = ImmersiveIceBlue,
                            indicatorColor = ImmersiveBorder.copy(alpha = 0.6f),
                            unselectedIconColor = ImmersiveTextMuted,
                            unselectedTextColor = ImmersiveTextMuted
                        ),
                        modifier = Modifier.testTag("nav_settings")
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentTab) {
                AppNavTab.TWIN_HUB -> TwinHubScreen(
                    viewModel = viewModel,
                    twinChats = twinChats,
                    memoryCount = memoryCount,
                    pendingDraftsCount = pendingDrafts.size,
                    securityCount = securityBlockedCount,
                    unansweredQuestionsCount = unansweredQuestions.size
                )
                AppNavTab.SMART_INBOX -> SmartInboxScreen(
                    viewModel = viewModel,
                    messages = allMessages,
                    pendingDrafts = pendingDrafts
                )
                AppNavTab.PERSONALITY_VAULT -> PersonalityVaultScreen(
                    viewModel = viewModel,
                    memories = allMemories,
                    questions = allQuestions
                )
                AppNavTab.SECURITY_SHIELD -> SecurityShieldScreen(
                    securityEvents = securityEvents,
                    blockedCount = securityBlockedCount
                )
                AppNavTab.SETTINGS -> SettingsScreen()
            }
        }
    }
}

