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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.NoAccounts
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SecurityEventEntity
import com.example.ui.theme.ImmersiveBorder
import com.example.ui.theme.ImmersiveDarkCard
import com.example.ui.theme.ImmersiveDarkSurface
import com.example.ui.theme.ImmersiveDarkSurfaceVariant
import com.example.ui.theme.ImmersiveDeepNavy
import com.example.ui.theme.ImmersiveErrorRed
import com.example.ui.theme.ImmersiveGreenContainer
import com.example.ui.theme.ImmersiveIceBlue
import com.example.ui.theme.ImmersiveNeonGreen
import com.example.ui.theme.ImmersiveTextMuted
import com.example.ui.theme.ImmersiveTextPrimary
import com.example.ui.theme.ImmersiveTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SecurityShieldScreen(
    securityEvents: List<SecurityEventEntity>,
    blockedCount: Int
) {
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
                    text = "Financial & Privacy Shield",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ImmersiveTextPrimary
                )
                Text(
                    text = "Strict hardware & data isolation guarantees for Ananta",
                    style = MaterialTheme.typography.bodySmall,
                    color = ImmersiveTextSecondary
                )
            }
        }

        // Live Shield Status Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("security_shield_hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ImmersiveDarkCard
                ),
                border = BorderStroke(1.dp, ImmersiveNeonGreen.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(ImmersiveGreenContainer)
                                    .border(1.5.dp, ImmersiveNeonGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = ImmersiveNeonGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "SHIELD STATUS: ACTIVE",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = ImmersiveTextPrimary,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Zero OTP & Bank Access Enforced",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ImmersiveNeonGreen
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ImmersiveGreenContainer,
                            border = BorderStroke(1.dp, ImmersiveNeonGreen.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "LOCKED",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ImmersiveNeonGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Virtual Ananta is structurally sandboxed from your banking apps, mobile wallets, and verification codes. No process or AI model can access, parse, or transmit financial credentials.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveTextSecondary
                    )
                }
            }
        }

        // Exclusion Policy Rules Breakdown
        item {
            Text(
                text = "Enforced Security Policies",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ImmersiveTextPrimary
            )
        }

        item {
            PolicyRuleCard(
                icon = Icons.Default.Password,
                title = "Zero OTP & Verification Access",
                description = "All one-time passwords, 2FA codes, and login verification notifications are rejected and suppressed immediately. Never logged or forwarded.",
                tag = "Zero-Access"
            )
        }

        item {
            PolicyRuleCard(
                icon = Icons.Default.AccountBalance,
                title = "Zero Wallets & Bank Integration",
                description = "eSewa, Khalti, IME Pay, ConnectIPS, and mobile banking queries trigger instant shield suppression. The clone cannot discuss account balances.",
                tag = "Prohibited"
            )
        }

        item {
            PolicyRuleCard(
                icon = Icons.Default.NoAccounts,
                title = "Anti-Nonsense & Group Isolation",
                description = "Notification reactions ('liked a message', emoji gestures) and group chats are strictly ignored unless Ananta is directly @mentioned.",
                tag = "Anti-Spam"
            )
        }

        // Live Shield Audit Logs
        item {
            Text(
                text = "Live Shield Interception Log (${securityEvents.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ImmersiveTextPrimary
            )
        }

        if (securityEvents.isEmpty()) {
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
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = ImmersiveBorder,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No security events recorded yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ImmersiveTextSecondary
                        )
                    }
                }
            }
        } else {
            items(securityEvents, key = { it.id }) { event ->
                SecurityEventItem(event = event)
            }
        }
    }
}

@Composable
fun PolicyRuleCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    tag: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = BorderStroke(1.dp, ImmersiveBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ImmersiveDarkSurfaceVariant)
                    .border(1.dp, ImmersiveBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ImmersiveIceBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ImmersiveDarkSurfaceVariant,
                        border = BorderStroke(1.dp, ImmersiveBorder)
                    ) {
                        Text(
                            text = tag,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = ImmersiveIceBlue
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ImmersiveTextSecondary
                )
            }
        }
    }
}

@Composable
fun SecurityEventItem(event: SecurityEventEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("security_event_${event.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = BorderStroke(
            1.dp,
            ImmersiveErrorRed.copy(alpha = 0.5f)
        )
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
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ImmersiveDarkSurfaceVariant,
                    border = BorderStroke(1.dp, ImmersiveErrorRed.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "BLOCKED: ${event.eventType}",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveErrorRed,
                        fontSize = 10.sp
                    )
                }

                Text(
                    text = SimpleDateFormat("h:mm a, MMM d", Locale.getDefault()).format(Date(event.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = ImmersiveTextMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Source: ${event.sender} (${event.sourcePlatform})",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = ImmersiveTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ImmersiveDarkSurface,
                border = BorderStroke(1.dp, ImmersiveBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Suppressed Snippet: \"${event.snippet}\"",
                    modifier = Modifier.padding(8.dp),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = ImmersiveTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = event.reason,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = ImmersiveNeonGreen
            )
        }
    }
}

