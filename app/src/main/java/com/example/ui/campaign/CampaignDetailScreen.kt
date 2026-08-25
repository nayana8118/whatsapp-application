package com.example.ui.campaign

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CampaignRecipient
import com.example.data.model.CampaignStatus
import com.example.data.model.SendMethod
import com.example.service.WhatsAppIntentHelper
import com.example.ui.components.CampaignStatusBadge
import com.example.ui.components.MethodBadge
import com.example.ui.components.RecipientStatusBadge
import com.example.ui.theme.BentoAlertBg
import com.example.ui.theme.BentoAlertText
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoPurpleDeep
import com.example.ui.theme.BentoPurpleLight
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.BentoPurpleText
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoTertiaryContainer
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.StatusDelivered
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusRead
import com.example.ui.theme.StatusSent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignDetailScreen(
    campaignId: Long,
    viewModel: CampaignViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToBatchSender: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val stateFlow = remember(campaignId) { viewModel.observeCampaignDetail(campaignId) }
    val uiState by stateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var isSendingCloudApi by remember { mutableStateOf(false) }

    val campaign = uiState.campaign

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = campaign?.name ?: "Campaign Details",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = BentoPurpleDeep
                    )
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BentoPurplePrimary)
            }
        } else {
            val dateFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
            val formattedDate = dateFormat.format(Date(campaign.createdAt))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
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
                                Text(
                                    text = campaign.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BentoTextPrimary
                                )
                                CampaignStatusBadge(status = campaign.status)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Created: $formattedDate",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MethodBadge(sendMethod = campaign.sendMethod)
                                if (campaign.targetGroup != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = BentoSecondaryContainer
                                    ) {
                                        Text(
                                            text = "Group: ${campaign.targetGroup}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BentoPurpleDeep,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Template Message",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = BentoPurpleDeep
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BentoSecondaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = campaign.messageBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                // Delivery Stats Breakdown (Bento Tiles)
                item {
                    Text(
                        text = "Delivery Statistics",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BentoPurpleDeep
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatMiniCard("Sent", "${campaign.sentCount}", BentoPurpleLight, BentoPurpleDeep, Modifier.weight(1f))
                        StatMiniCard("Delivered", "${campaign.deliveredCount}", BentoSecondaryContainer, BentoPurpleDeep, Modifier.weight(1f))
                        StatMiniCard("Read", "${campaign.readCount}", BentoTertiaryContainer, BentoPurpleDeep, Modifier.weight(1f))
                        StatMiniCard("Failed", "${campaign.failedCount}", BentoAlertBg, BentoAlertText, Modifier.weight(1f))
                    }
                }

                // Execution Action Buttons
                item {
                    if (campaign.sendMethod == SendMethod.DIRECT_INTENT) {
                        Button(
                            onClick = { onNavigateToBatchSender(campaign.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Open Step-by-Step Intent Sender",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    isSendingCloudApi = true
                                    viewModel.runCloudApiCampaign(campaign.id) { success ->
                                        isSendingCloudApi = false
                                        val msg = if (success) "Cloud API Campaign finished successfully!" else "Some messages failed or rate-limited. Review errors below."
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                },
                                enabled = !isSendingCloudApi && (campaign.status != CampaignStatus.COMPLETED),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary)
                            ) {
                                if (isSendingCloudApi) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sending via Meta Cloud API...")
                                } else {
                                    Icon(Icons.Filled.Cloud, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Send via WhatsApp Cloud API",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            if (campaign.failedCount > 0) {
                                OutlinedButton(
                                    onClick = { viewModel.retryFailedRecipients(campaign.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = BentoPurplePrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reset & Retry ${campaign.failedCount} Failed Recipient(s)", color = BentoPurplePrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Recipients Breakdown
                item {
                    Text(
                        text = "Recipients (${uiState.recipients.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BentoPurpleDeep
                    )
                }

                items(uiState.recipients, key = { it.id }) { recipient ->
                    RecipientDetailItem(
                        recipient = recipient,
                        onDirectSendClick = {
                            try {
                                val intent = WhatsAppIntentHelper.createDirectChatIntent(
                                    context = context,
                                    rawPhoneNumber = recipient.phoneNumber,
                                    messageText = recipient.personalizedMessage,
                                    preferBusiness = uiState.settings.useWhatsAppBusinessIfAvailable
                                )
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "WhatsApp is not installed or cannot handle this link.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun StatMiniCard(
    label: String,
    value: String,
    containerColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                color = textColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = textColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun RecipientDetailItem(
    recipient: CampaignRecipient,
    onDirectSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipient.contactName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = BentoTextPrimary
                    )
                    Text(
                        text = recipient.phoneNumber,
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoTextSecondary
                    )
                }
                RecipientStatusBadge(status = recipient.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BentoSecondaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = recipient.personalizedMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = BentoTextPrimary,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (recipient.errorMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Error: ${recipient.errorMessage}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = BentoAlertText
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDirectSendClick) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(14.dp), tint = BentoPurplePrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Direct Send via WhatsApp", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BentoPurplePrimary)
                }
            }
        }
    }
}
