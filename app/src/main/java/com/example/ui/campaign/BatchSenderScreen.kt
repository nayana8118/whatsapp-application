package com.example.ui.campaign

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.RecipientStatus
import com.example.service.WhatsAppIntentHelper
import com.example.ui.components.RecipientStatusBadge
import com.example.ui.theme.BentoAlertBg
import com.example.ui.theme.BentoAlertText
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurpleDeep
import com.example.ui.theme.BentoPurpleLight
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoTertiaryContainer
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.BentoTrack
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusRead

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchSenderScreen(
    viewModel: BatchSenderViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val campaign = uiState.campaign
    val total = uiState.recipients.size
    val current = uiState.currentRecipient
    val progress = if (total > 0) (uiState.sentCount + uiState.failedCount + uiState.skippedCount).toFloat() / total.toFloat() else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "WhatsApp Intent Queue",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = BentoPurpleDeep
                        )
                        Text(
                            text = campaign?.name ?: "Campaign Queue",
                            style = MaterialTheme.typography.labelSmall,
                            color = BentoTextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = BentoPurpleDeep
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BentoBackground
                )
            )
        },
        containerColor = BentoBackground,
        modifier = modifier
    ) { innerPadding ->
        if (campaign == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BentoPurplePrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Queue Progress Bar (Bento style)
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Progress: ${uiState.sentCount + uiState.failedCount + uiState.skippedCount} of $total processed",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = BentoTextPrimary
                                )
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = BentoPurplePrimary)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = BentoPurplePrimary,
                                trackColor = BentoTrack,
                                strokeCap = StrokeCap.Round
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("✅ Sent: ${uiState.sentCount}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BentoPurpleDeep)
                                Text("❌ Failed: ${uiState.failedCount}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BentoAlertText)
                                Text("⏭️ Skipped: ${uiState.skippedCount}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BentoTextSecondary)
                                Text("⏳ Pending: ${uiState.pendingCount}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BentoPurplePrimary)
                            }
                        }
                    }
                }

                // Cooldown Delay Indicator Banner
                if (uiState.isCooldownActive) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BentoSecondaryContainer),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Timer,
                                        contentDescription = null,
                                        tint = BentoPurpleDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Anti-Spam Safety Pacing: ${uiState.cooldownSecondsRemaining}s",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BentoPurpleDeep
                                    )
                                }
                                TextButton(onClick = { viewModel.skipCooldown() }) {
                                    Text("Skip Delay", color = BentoPurplePrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // If all finished
                if (uiState.isFinished) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = BentoSecondaryContainer),
                            border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(BentoPurplePrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.DoneAll, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "All Messages Processed!",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = BentoPurpleDeep,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Successfully processed $total recipient messages in compliance with WhatsApp limits.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = BentoTextSecondary
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = onNavigateBack,
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Return to Campaign Details", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else if (current != null) {
                    // Active Recipient Card
                    item {
                        Text(
                            text = "Current Recipient (${uiState.currentIndex + 1}/$total)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BentoPurpleDeep
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(BentoPurpleLight),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Person, contentDescription = null, tint = BentoPurpleDeep)
                                        }
                                        Column {
                                            Text(
                                                text = current.contactName,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = BentoTextPrimary
                                            )
                                            Text(
                                                text = current.phoneNumber,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = BentoTextSecondary
                                            )
                                        }
                                    }
                                    RecipientStatusBadge(status = current.status)
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "Personalized Message:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BentoPurpleDeep
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BentoSecondaryContainer.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = current.personalizedMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BentoTextPrimary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Main Launch WhatsApp Button
                                Button(
                                    onClick = {
                                        try {
                                            val mediaUri = campaign.mediaUri?.let { Uri.parse(it) }
                                            val intent = WhatsAppIntentHelper.createDirectChatIntent(
                                                context = context,
                                                rawPhoneNumber = current.phoneNumber,
                                                messageText = current.personalizedMessage,
                                                mediaUri = mediaUri,
                                                preferBusiness = uiState.settings.useWhatsAppBusinessIfAvailable
                                            )
                                            context.startActivity(intent)

                                            // Auto mark as sent or offer confirmation
                                            viewModel.markCurrentAndAdvance(context, RecipientStatus.SENT)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Cannot open WhatsApp: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                            viewModel.markCurrentAndAdvance(context, RecipientStatus.FAILED, e.localizedMessage)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary)
                                ) {
                                    Icon(Icons.Filled.Send, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Open WhatsApp & Send",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Manual Action Bar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.markCurrentAndAdvance(context, RecipientStatus.SENT) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = BentoPurpleDeep)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Mark Sent", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BentoPurpleDeep)
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.markCurrentAndAdvance(context, RecipientStatus.SKIPPED) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp), tint = BentoTextSecondary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Skip", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BentoTextSecondary)
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.markCurrentAndAdvance(context, RecipientStatus.FAILED, "Marked Failed by User") },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = BentoAlertText)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Failed", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BentoAlertText)
                                    }
                                }
                            }
                        }
                    }
                }

                // Queue preview list
                item {
                    Text(
                        text = "Full Queue (${uiState.recipients.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BentoPurpleDeep
                    )
                }

                itemsIndexed(uiState.recipients) { idx, itemRecipient ->
                    val isCurrent = idx == uiState.currentIndex
                    QueueItemCard(
                        recipient = itemRecipient,
                        index = idx + 1,
                        isCurrent = isCurrent,
                        onClick = { viewModel.jumpToIndex(idx) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun QueueItemCard(
    recipient: com.example.data.model.CampaignRecipient,
    index: Int,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrent) BentoPurpleContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, if (isCurrent) BentoPurplePrimary else BentoBorder.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isCurrent) BentoPurplePrimary else BentoSecondaryContainer
                ) {
                    Text(
                        text = "$index",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrent) Color.White else BentoPurpleDeep
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Column {
                    Text(
                        text = recipient.contactName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium),
                        color = BentoTextPrimary
                    )
                    Text(
                        text = recipient.phoneNumber,
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoTextSecondary
                    )
                }
            }

            RecipientStatusBadge(status = recipient.status)
        }
    }
}
