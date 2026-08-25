package com.example.ui.dashboard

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Campaign
import com.example.data.model.CampaignStatus
import com.example.ui.components.CampaignStatusBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MethodBadge
import com.example.ui.components.PolicyWarningBanner
import com.example.ui.components.StatCard
import com.example.ui.theme.BentoAlertBg
import com.example.ui.theme.BentoAlertText
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurpleDeep
import com.example.ui.theme.BentoPurpleLight
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.BentoPurpleText
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoTertiaryContainer
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.BentoTrack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onCreateCampaignClick: () -> Unit,
    onManageContactsClick: () -> Unit,
    onCampaignClick: (Long) -> Unit,
    onViewAllCampaignsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Dashboard",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                ),
                                color = BentoPurpleDeep
                            )
                            Text(
                                text = "Welcome back, Campaigner",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary
                            )
                        }

                        // Avatar Circle
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(BentoPurpleContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "AD",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = BentoPurpleDeep
                            )
                        }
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
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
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
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    PolicyWarningBanner()
                }

                // Bento Grid Row 1: Sent Messages (Highlight) & Failed (Alert)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Bento Large Highlight Tile (Sent Messages)
                        Card(
                            modifier = Modifier
                                .weight(1.8f)
                                .height(130.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = BentoPurpleLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "SENT MESSAGES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        fontSize = 11.sp
                                    ),
                                    color = BentoPurpleText.copy(alpha = 0.85f)
                                )

                                Column {
                                    Text(
                                        text = "${uiState.totalSent}",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 32.sp
                                        ),
                                        color = BentoPurpleDeep
                                    )
                                    Text(
                                        text = "↑ Active delivery tracking",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = BentoPurpleText
                                    )
                                }
                            }
                        }

                        // Bento Alert Tile (Failed)
                        Card(
                            modifier = Modifier
                                .weight(1.2f)
                                .height(130.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = BentoAlertBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = BentoAlertText,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${uiState.totalFailed}",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp
                                    ),
                                    color = BentoAlertText
                                )
                                Text(
                                    text = "FAILED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        fontSize = 10.sp
                                    ),
                                    color = BentoAlertText.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                // Bento Grid Row 2: Contacts & Scheduled (Split Tiles)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Bento Contacts Tile
                        StatCard(
                            title = "Contacts",
                            value = "${uiState.totalContacts}",
                            icon = Icons.Filled.People,
                            iconColor = BentoPurpleDeep,
                            containerColor = BentoSecondaryContainer,
                            contentColor = BentoPurpleDeep,
                            borderColor = null,
                            subtitle = "${uiState.optedInContacts} Opted-In",
                            modifier = Modifier.weight(1f),
                            onClick = onManageContactsClick
                        )

                        // Bento Scheduled Tile
                        StatCard(
                            title = "Scheduled",
                            value = "${uiState.scheduledCampaigns}",
                            icon = Icons.Filled.Schedule,
                            iconColor = BentoPurpleDeep,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = BentoPurpleDeep,
                            borderColor = BentoBorder,
                            subtitle = if (uiState.scheduledCampaigns == 0) "Queue ready" else "In queue",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Bento Hero Action Card ("New Campaign")
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCreateCampaignClick() },
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = BentoPurplePrimary),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            // Subtle background circle accent
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .offset(x = 180.dp, y = 20.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "New Campaign",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
                                        ),
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Start sending personalized WhatsApp messages now.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BentoPurpleContainer
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = BentoPurpleContainer,
                                    modifier = Modifier.clickable { onCreateCampaignClick() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Send,
                                            contentDescription = null,
                                            tint = BentoPurpleDeep,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Create Now",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            color = BentoPurpleDeep
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active / Top Live Campaign Bento Card (if any campaigns exist)
                val activeCampaign = uiState.recentCampaigns.firstOrNull { it.status == CampaignStatus.IN_PROGRESS }
                    ?: uiState.recentCampaigns.firstOrNull()

                if (activeCampaign != null) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCampaignClick(activeCampaign.id) },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                                    Text(
                                        text = "ACTIVE CAMPAIGN",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            fontSize = 11.sp
                                        ),
                                        color = BentoTextSecondary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (activeCampaign.status == CampaignStatus.IN_PROGRESS) BentoPurpleLight else BentoSecondaryContainer
                                    ) {
                                        Text(
                                            text = if (activeCampaign.status == CampaignStatus.IN_PROGRESS) "LIVE" else activeCampaign.status.name,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BentoPurpleDeep,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(BentoTertiaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.RocketLaunch,
                                            contentDescription = null,
                                            tint = BentoPurpleDeep,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activeCampaign.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BentoTextPrimary
                                        )
                                        val percent = if (activeCampaign.totalRecipients > 0) {
                                            (activeCampaign.sentCount * 100) / activeCampaign.totalRecipients
                                        } else 0
                                        Text(
                                            text = "${activeCampaign.sentCount}/${activeCampaign.totalRecipients} Sent • $percent%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BentoTextSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                val progress = if (activeCampaign.totalRecipients > 0) {
                                    activeCampaign.sentCount.toFloat() / activeCampaign.totalRecipients.toFloat()
                                } else 0f

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = BentoPurplePrimary,
                                    trackColor = BentoTrack,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }

                // Recent Campaigns Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Campaigns",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = BentoPurpleDeep
                        )
                        if (uiState.recentCampaigns.isNotEmpty()) {
                            Text(
                                text = "View All",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = BentoPurplePrimary
                                ),
                                modifier = Modifier.clickable { onViewAllCampaignsClick() }
                            )
                        }
                    }
                }

                if (uiState.recentCampaigns.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.Analytics,
                            title = "No Campaigns Yet",
                            subtitle = "Create your first personalized WhatsApp campaign to get started."
                        )
                    }
                } else {
                    items(uiState.recentCampaigns, key = { it.id }) { campaign ->
                        RecentCampaignItem(
                            campaign = campaign,
                            onClick = { onCampaignClick(campaign.id) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun RecentCampaignItem(
    campaign: Campaign,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(campaign.createdAt))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                Text(
                    text = campaign.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = BentoTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                CampaignStatusBadge(status = campaign.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = campaign.messageBody,
                style = MaterialTheme.typography.bodySmall,
                color = BentoTextSecondary,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MethodBadge(sendMethod = campaign.sendMethod)
                    Text(
                        text = "${campaign.sentCount}/${campaign.totalRecipients} sent",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = BentoTextSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = BentoTextSecondary
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Details",
                        tint = BentoTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

