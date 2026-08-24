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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IncomingMessageEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.ImmersiveBorder
import com.example.ui.theme.ImmersiveBorderMuted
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class InboxFilter(val label: String) {
    ALL("All Streams"),
    PENDING_DRAFTS("Approvals"),
    AUTO_REPLIED("Auto-Replied"),
    IGNORED("Filtered"),
    BLOCKED("Shielded")
}

@Composable
fun SmartInboxScreen(
    viewModel: MainViewModel,
    messages: List<IncomingMessageEntity>,
    pendingDrafts: List<IncomingMessageEntity>
) {
    var selectedFilter by remember { mutableStateOf(InboxFilter.ALL) }
    var showSimulateDialog by remember { mutableStateOf(false) }
    var editingDraftMessage by remember { mutableStateOf<IncomingMessageEntity?>(null) }
    var editedDraftText by remember { mutableStateOf("") }

    val filteredMessages = when (selectedFilter) {
        InboxFilter.ALL -> messages
        InboxFilter.PENDING_DRAFTS -> messages.filter { it.status == "DRAFT_NEEDS_APPROVAL" }
        InboxFilter.AUTO_REPLIED -> messages.filter { it.status == "REPLIED_AUTO" || it.status == "APPROVED_BY_ANANTA" }
        InboxFilter.IGNORED -> messages.filter { it.status == "IGNORED_REACTION" || it.status == "IGNORED_GROUP_UNSOLICITED" }
        InboxFilter.BLOCKED -> messages.filter { it.status == "BLOCKED_FINANCIAL_SHIELD" }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with simulation action & clear history
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Smart Inbox & Interceptor",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary
                        )
                        Text(
                            text = "Anti-Nonsense filter & Roman Nepali clone engine",
                            style = MaterialTheme.typography.bodySmall,
                            color = ImmersiveTextSecondary
                        )
                    }

                    Row {
                        IconButton(
                            onClick = { viewModel.clearMessageHistory() },
                            modifier = Modifier.testTag("clear_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear History",
                                tint = ImmersiveTextMuted
                            )
                        }
                    }
                }
            }

            // Filter Chips
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(InboxFilter.values()) { filter ->
                        val count = when (filter) {
                            InboxFilter.ALL -> messages.size
                            InboxFilter.PENDING_DRAFTS -> messages.count { it.status == "DRAFT_NEEDS_APPROVAL" }
                            InboxFilter.AUTO_REPLIED -> messages.count { it.status == "REPLIED_AUTO" || it.status == "APPROVED_BY_ANANTA" }
                            InboxFilter.IGNORED -> messages.count { it.status == "IGNORED_REACTION" || it.status == "IGNORED_GROUP_UNSOLICITED" }
                            InboxFilter.BLOCKED -> messages.count { it.status == "BLOCKED_FINANCIAL_SHIELD" }
                        }

                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    "${filter.label} ($count)",
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedFilter == filter) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ImmersiveIceBlue,
                                selectedLabelColor = ImmersiveDeepNavy,
                                containerColor = ImmersiveDarkSurfaceVariant,
                                labelColor = ImmersiveTextSecondary
                            ),
                            border = BorderStroke(1.dp, if (selectedFilter == filter) ImmersiveIceBlue else ImmersiveBorder)
                        )
                    }
                }
            }

            // Approval Queue Callout if pending drafts exist
            if (pendingDrafts.isNotEmpty() && selectedFilter != InboxFilter.PENDING_DRAFTS) {
                item {
                    PendingDraftsBanner(
                        pendingCount = pendingDrafts.size,
                        onViewDrafts = { selectedFilter = InboxFilter.PENDING_DRAFTS }
                    )
                }
            }

            // Messages Stream
            if (filteredMessages.isEmpty()) {
                item {
                    EmptyInboxState(filter = selectedFilter)
                }
            } else {
                items(filteredMessages, key = { it.id }) { msg ->
                    IncomingMessageCard(
                        message = msg,
                        onApprove = { viewModel.approveDraft(msg.id) },
                        onReject = { viewModel.rejectDraft(msg.id) },
                        onEdit = {
                            editingDraftMessage = msg
                            editedDraftText = msg.generatedReply
                        }
                    )
                }
            }
        }

        // Floating Action Button to simulate test incoming chats
        FloatingActionButton(
            onClick = { showSimulateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("simulate_incoming_fab"),
            containerColor = ImmersiveIceBlue,
            contentColor = ImmersiveDeepNavy,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Simulate Message"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Test Message",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }

    // Dialog for Simulating incoming chats
    if (showSimulateDialog) {
        SimulateMessageDialog(
            onDismiss = { showSimulateDialog = false },
            onSimulate = { sender, platform, isGroup, text, isFirstTime ->
                viewModel.simulateMessage(sender, platform, isGroup, text, isFirstTime)
                showSimulateDialog = false
            }
        )
    }

    // Dialog for Editing and Approving low-confidence draft
    if (editingDraftMessage != null) {
        AlertDialog(
            onDismissRequest = { editingDraftMessage = null },
            containerColor = ImmersiveDarkCard,
            title = {
                Text(
                    text = "Edit & Approve Draft Reply",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ImmersiveTextPrimary
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Sender: ${editingDraftMessage?.senderName} (${editingDraftMessage?.senderPlatform})",
                        style = MaterialTheme.typography.labelMedium,
                        color = ImmersiveIceBlue
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Original message: \"${editingDraftMessage?.rawContent}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveTextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = editedDraftText,
                        onValueChange = { editedDraftText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_draft_text_field"),
                        label = { Text("Ananta's Approved Reply", color = ImmersiveIceBlue) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ImmersiveTextPrimary,
                            unfocusedTextColor = ImmersiveTextPrimary,
                            focusedContainerColor = ImmersiveDarkSurface,
                            unfocusedContainerColor = ImmersiveDarkSurface,
                            focusedBorderColor = ImmersiveIceBlue,
                            unfocusedBorderColor = ImmersiveBorder
                        ),
                        maxLines = 6
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = editingDraftMessage?.id ?: return@Button
                        viewModel.approveDraft(id, editedDraftText)
                        editingDraftMessage = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ImmersiveIceBlue,
                        contentColor = ImmersiveDeepNavy
                    ),
                    modifier = Modifier.testTag("confirm_edit_approve_button")
                ) {
                    Text("Approve & Send", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingDraftMessage = null }) {
                    Text("Cancel", color = ImmersiveTextMuted)
                }
            }
        )
    }
}

@Composable
fun IncomingMessageCard(
    message: IncomingMessageEntity,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("incoming_message_card_${message.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = if (message.status == "DRAFT_NEEDS_APPROVAL") {
            BorderStroke(1.5.dp, ImmersiveIceBlue)
        } else if (message.status == "BLOCKED_FINANCIAL_SHIELD") {
            BorderStroke(1.dp, ImmersiveErrorRed.copy(alpha = 0.6f))
        } else {
            BorderStroke(1.dp, ImmersiveBorder)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row: Sender Info, Platform badge, Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ImmersiveDarkSurfaceVariant)
                            .border(1.dp, ImmersiveBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = message.senderName.take(1).uppercase(Locale.getDefault()),
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveIceBlue,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = message.senderName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ImmersiveTextPrimary
                            )
                            if (message.isGroupChat) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ImmersiveDarkSurfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Groups,
                                            contentDescription = null,
                                            modifier = Modifier.size(10.dp),
                                            tint = ImmersiveTextSecondary
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Group", fontSize = 9.sp, color = ImmersiveTextSecondary)
                                    }
                                }
                            }
                        }
                        Text(
                            text = message.senderPlatform,
                            style = MaterialTheme.typography.labelSmall,
                            color = ImmersiveIceBlue,
                            fontSize = 11.sp
                        )
                    }
                }

                Text(
                    text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = ImmersiveTextMuted
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Incoming Message Bubble
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ImmersiveDarkSurface,
                border = BorderStroke(1.dp, ImmersiveBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Incoming:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = message.rawContent,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ImmersiveTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Virtual Ananta's Decision & Action Banner
            StatusBadgeAndAction(message = message)

            // If low-confidence draft waiting for permission
            if (message.status == "DRAFT_NEEDS_APPROVAL") {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("approve_draft_button_${message.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ImmersiveIceBlue,
                            contentColor = ImmersiveDeepNavy
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Approve", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ImmersiveDarkSurfaceVariant,
                            contentColor = ImmersiveTextPrimary
                        ),
                        border = BorderStroke(1.dp, ImmersiveBorder),
                        modifier = Modifier.testTag("edit_draft_button_${message.id}")
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 12.sp)
                    }

                    IconButton(
                        onClick = onReject,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(ImmersiveDarkSurfaceVariant)
                            .border(1.dp, ImmersiveBorder, CircleShape)
                            .testTag("reject_draft_button_${message.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Reject Draft",
                            tint = ImmersiveErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadgeAndAction(message: IncomingMessageEntity) {
    val (badgeBg, badgeFg, label) = when (message.status) {
        "REPLIED_AUTO" -> Triple(
            ImmersiveGreenContainer,
            ImmersiveNeonGreen,
            "AUTO-REPLIED (ROMAN NEPALI/ENG)"
        )
        "APPROVED_BY_ANANTA" -> Triple(
            ImmersiveDarkSurfaceVariant,
            ImmersiveIceBlue,
            "APPROVED BY ANANTA & SENT"
        )
        "DRAFT_NEEDS_APPROVAL" -> Triple(
            ImmersiveDarkSurfaceVariant,
            ImmersiveIceBlueLight,
            "PAUSED: REQUIRES ANANTA'S PERMISSION"
        )
        "IGNORED_REACTION" -> Triple(
            ImmersiveDarkSurfaceVariant,
            ImmersiveTextMuted,
            "IGNORED REACTION / GESTURE"
        )
        "IGNORED_GROUP_UNSOLICITED" -> Triple(
            ImmersiveDarkSurfaceVariant,
            ImmersiveTextMuted,
            "UNSOLICITED GROUP CHAT FILTERED"
        )
        "BLOCKED_FINANCIAL_SHIELD" -> Triple(
            ImmersiveDarkSurfaceVariant,
            ImmersiveErrorRed,
            "SECURITY SHIELD: ZERO OTP ACCESS"
        )
        else -> Triple(
            ImmersiveDarkSurfaceVariant,
            ImmersiveTextSecondary,
            message.status
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = badgeBg,
                border = BorderStroke(1.dp, ImmersiveBorder)
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg,
                    fontSize = 10.sp
                )
            }

            if (message.confidenceScore > 0f) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ImmersiveDarkSurface,
                    border = BorderStroke(1.dp, ImmersiveBorder)
                ) {
                    Text(
                        text = "Confidence ${(message.confidenceScore * 100).toInt()}%",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = ImmersiveTextMuted
                    )
                }
            }
        }

        if (message.generatedReply.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ImmersiveDarkSurfaceVariant,
                border = BorderStroke(1.dp, ImmersiveBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = ImmersiveIceBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (message.status == "DRAFT_NEEDS_APPROVAL") "Proposed Draft:" else "Virtual Ananta Output:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveIceBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message.generatedReply,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ImmersiveTextPrimary
                    )
                }
            }
        }

        if (message.toolDetails.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Tool:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = ImmersiveTextMuted
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ImmersiveDarkSurface,
                    border = BorderStroke(1.dp, ImmersiveBorder)
                ) {
                    Text(
                        text = message.toolDetails,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = ImmersiveIceBlue
                    )
                }
            }
        }

        if (message.rationale.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Reason: ${message.rationale}",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = ImmersiveTextSecondary
            )
        }
    }
}

@Composable
fun PendingDraftsBanner(pendingCount: Int, onViewDrafts: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pending_drafts_banner"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveDarkCard
        ),
        border = BorderStroke(1.dp, ImmersiveIceBlue)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = ImmersiveIceBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "$pendingCount low-confidence message(s) paused for review",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = ImmersiveTextPrimary
                )
            }
            TextButton(onClick = onViewDrafts) {
                Text("View All", fontWeight = FontWeight.Bold, color = ImmersiveIceBlue)
            }
        }
    }
}

@Composable
fun EmptyInboxState(filter: InboxFilter) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Forum,
            contentDescription = null,
            tint = ImmersiveBorder,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No messages under '${filter.label}'",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = ImmersiveTextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Tap 'Test Message' to simulate incoming WhatsApp, Messenger or SMS chats!",
            style = MaterialTheme.typography.bodySmall,
            color = ImmersiveTextSecondary
        )
    }
}

@Composable
fun SimulateMessageDialog(
    onDismiss: () -> Unit,
    onSimulate: (sender: String, platform: String, isGroup: Boolean, text: String, isFirstTime: Boolean) -> Unit
) {
    var sender by remember { mutableStateOf("Rohan") }
    var platform by remember { mutableStateOf("WhatsApp") }
    var isGroup by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("K chha bro, k gardai chhos?") }
    var isFirstTime by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ImmersiveDarkCard,
        title = {
            Text(
                text = "Simulate Incoming Phone Message",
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
                Text(
                    text = "Pick a preset to test Virtual Ananta's smart rules:",
                    style = MaterialTheme.typography.labelSmall,
                    color = ImmersiveTextSecondary
                )

                // Quick Presets
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        PresetChip(
                            label = "🇳🇵 Roman Nepali Greeting",
                            onClick = {
                                sender = "Rohan"
                                platform = "WhatsApp"
                                isGroup = false
                                text = "K chha bro, k gardai chhos? Aile bhetna milchha?"
                                isFirstTime = true
                            }
                        )
                    }
                    item {
                        PresetChip(
                            label = "👥 Class Group Spam",
                            onClick = {
                                sender = "Chemistry Group"
                                platform = "Class Group"
                                isGroup = true
                                text = "Guys tomorrow's lab report submit garnu parcha ki nai?"
                                isFirstTime = false
                            }
                        )
                    }
                    item {
                        PresetChip(
                            label = "😂 Reaction Notification",
                            onClick = {
                                sender = "Sneha"
                                platform = "Messenger"
                                isGroup = false
                                text = "Sneha reacted with 😂 to your message"
                                isFirstTime = false
                            }
                        )
                    }
                    item {
                        PresetChip(
                            label = "🛡️ Bank / OTP Code",
                            onClick = {
                                sender = "Bank Nepal"
                                platform = "SMS"
                                isGroup = false
                                text = "Your eSewa verification OTP is 729104 for payment."
                                isFirstTime = false
                            }
                        )
                    }
                    item {
                        PresetChip(
                            label = "❓ Sensitive Pause",
                            onClick = {
                                sender = "Aashish"
                                platform = "WhatsApp"
                                isGroup = false
                                text = "Bro why didn't you pick up yesterday? Are you mad at me?"
                                isFirstTime = false
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = sender,
                    onValueChange = { sender = it },
                    label = { Text("Sender Name", color = ImmersiveIceBlue) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ImmersiveTextPrimary,
                        unfocusedTextColor = ImmersiveTextPrimary,
                        focusedContainerColor = ImmersiveDarkSurface,
                        unfocusedContainerColor = ImmersiveDarkSurface,
                        focusedBorderColor = ImmersiveIceBlue,
                        unfocusedBorderColor = ImmersiveBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = platform,
                    onValueChange = { platform = it },
                    label = { Text("Platform", color = ImmersiveIceBlue) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ImmersiveTextPrimary,
                        unfocusedTextColor = ImmersiveTextPrimary,
                        focusedContainerColor = ImmersiveDarkSurface,
                        unfocusedContainerColor = ImmersiveDarkSurface,
                        focusedBorderColor = ImmersiveIceBlue,
                        unfocusedBorderColor = ImmersiveBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Message Text", color = ImmersiveIceBlue) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ImmersiveTextPrimary,
                        unfocusedTextColor = ImmersiveTextPrimary,
                        focusedContainerColor = ImmersiveDarkSurface,
                        unfocusedContainerColor = ImmersiveDarkSurface,
                        focusedBorderColor = ImmersiveIceBlue,
                        unfocusedBorderColor = ImmersiveBorder
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Is Group Chat?", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextPrimary)
                    Switch(checked = isGroup, onCheckedChange = { isGroup = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("First Time Sender?", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextPrimary)
                    Switch(checked = isFirstTime, onCheckedChange = { isFirstTime = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSimulate(sender, platform, isGroup, text, isFirstTime) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ImmersiveIceBlue,
                    contentColor = ImmersiveDeepNavy
                ),
                modifier = Modifier.testTag("simulate_dialog_submit_button")
            ) {
                Text("Process Message", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ImmersiveTextMuted)
            }
        }
    )
}

@Composable
fun PresetChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = ImmersiveDarkSurfaceVariant,
        border = BorderStroke(1.dp, ImmersiveBorder)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = ImmersiveTextPrimary
        )
    }
}

