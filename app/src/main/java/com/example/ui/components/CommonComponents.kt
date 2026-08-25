package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CampaignStatus
import com.example.data.model.RecipientStatus
import com.example.data.model.SendMethod
import com.example.service.MessagePersonalizer
import com.example.ui.theme.BentoAlertBg
import com.example.ui.theme.BentoAlertText
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurpleDeep
import com.example.ui.theme.BentoPurpleLight
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.BentoPurpleText
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoTertiaryContainer
import com.example.ui.theme.StatusDelivered
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusRead
import com.example.ui.theme.StatusScheduled
import com.example.ui.theme.StatusSent

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color? = BentoBorder,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderColor?.let { BorderStroke(1.dp, it.copy(alpha = 0.6f)) },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        fontSize = 11.sp
                    ),
                    color = contentColor.copy(alpha = 0.75f)
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    ),
                    color = contentColor
                )

                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = contentColor.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun RecipientStatusBadge(status: RecipientStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor, icon, label) = when (status) {
        RecipientStatus.PENDING -> Quad(BentoSecondaryContainer, BentoPurpleDeep, Icons.Filled.HourglassTop, "Pending")
        RecipientStatus.SENT -> Quad(BentoPurpleContainer, BentoPurpleDeep, Icons.Filled.Send, "Sent")
        RecipientStatus.DELIVERED -> Quad(BentoSecondaryContainer, BentoPurpleDeep, Icons.Filled.CheckCircle, "Delivered")
        RecipientStatus.READ -> Quad(BentoPurpleLight.copy(alpha = 0.5f), BentoPurpleDeep, Icons.Filled.MarkEmailRead, "Read")
        RecipientStatus.FAILED -> Quad(BentoAlertBg, BentoAlertText, Icons.Filled.Error, "Failed")
        RecipientStatus.SKIPPED -> Quad(Color(0xFFE6E1E5), Color(0xFF49454F), Icons.Filled.Info, "Skipped")
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = textColor
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun CampaignStatusBadge(status: CampaignStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label) = when (status) {
        CampaignStatus.DRAFT -> Triple(BentoSecondaryContainer, BentoPurpleDeep, "Draft")
        CampaignStatus.SCHEDULED -> Triple(BentoTertiaryContainer, BentoPurpleDeep, "Scheduled")
        CampaignStatus.IN_PROGRESS -> Triple(BentoPurpleLight, BentoPurpleDeep, "LIVE")
        CampaignStatus.COMPLETED -> Triple(BentoPurpleContainer, BentoPurpleDeep, "Completed")
        CampaignStatus.CANCELLED -> Triple(Color(0xFFE6E1E5), Color(0xFF49454F), "Cancelled")
        CampaignStatus.FAILED -> Triple(BentoAlertBg, BentoAlertText, "Failed")
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun MethodBadge(sendMethod: SendMethod, modifier: Modifier = Modifier) {
    val (label, icon) = when (sendMethod) {
        SendMethod.DIRECT_INTENT -> "WhatsApp Intent" to Icons.Filled.Send
        SendMethod.CLOUD_API -> "Cloud API" to Icons.Filled.Shield
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = BentoSecondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = BentoPurpleDeep
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = BentoPurpleDeep
            )
        }
    }
}

@Composable
fun OptInBadge(isOptedIn: Boolean, modifier: Modifier = Modifier) {
    val text = if (isOptedIn) "Opted-In" else "No Consent"
    val color = if (isOptedIn) BentoPurpleDeep else BentoAlertText
    val bg = if (isOptedIn) BentoPurpleContainer else BentoAlertBg

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VariableChipRow(
    onVariableSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Tap variable to insert into message:",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MessagePersonalizer.AVAILABLE_VARIABLES.forEach { (variable, description) ->
                AssistChip(
                    onClick = { onVariableSelected(variable) },
                    label = { Text(variable, fontWeight = FontWeight.Bold, color = BentoPurpleDeep) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = BentoPurplePrimary
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = BentoSecondaryContainer,
                        labelColor = BentoPurpleDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = null
                )
            }
        }
    }
}

@Composable
fun PolicyWarningBanner(
    text: String = "Policy Compliance: Ensure recipients have provided prior opt-in consent for WhatsApp marketing messages to prevent account restrictions.",
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = BentoAlertBg.copy(alpha = 0.55f)
        ),
        border = BorderStroke(1.dp, BentoAlertBg)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = BentoAlertText,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = BentoAlertText
            )
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(BentoSecondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = BentoPurpleDeep
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

