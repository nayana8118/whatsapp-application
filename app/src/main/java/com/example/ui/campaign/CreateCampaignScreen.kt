package com.example.ui.campaign

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Attachment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Contact
import com.example.data.model.MessageTemplate
import com.example.data.model.SendMethod
import com.example.ui.components.OptInBadge
import com.example.ui.components.PolicyWarningBanner
import com.example.ui.components.VariableChipRow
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
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusRead
import com.example.ui.theme.StatusSent

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateCampaignScreen(
    viewModel: CreateCampaignViewModel,
    onNavigateToBatchSender: (Long) -> Unit,
    onNavigateToCampaignDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showTemplatePicker by remember { mutableStateOf(false) }
    var showPreviewConfirmationDialog by remember { mutableStateOf(false) }
    var showRecipientSelectDialog by remember { mutableStateOf(false) }
    var isScheduledEnabled by remember { mutableStateOf(false) }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setMediaAttachment(uri, "image/*")
            Toast.makeText(context, "Media attached", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Create Campaign",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = BentoPurpleDeep
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BentoBackground
                )
            )
        },
        containerColor = BentoBackground,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
                PolicyWarningBanner()
            }

            // Campaign Name
            item {
                OutlinedTextField(
                    value = uiState.campaignName,
                    onValueChange = { viewModel.onNameChange(it) },
                    label = { Text("Campaign Name") },
                    placeholder = { Text("e.g. VIP Summer Announcement", color = BentoTextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                )
            }

            // Message Template Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Message Content",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BentoPurpleDeep
                    )
                    OutlinedButton(
                        onClick = { showTemplatePicker = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp), tint = BentoPurplePrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Use Template", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = BentoPurplePrimary)
                    }
                }
            }

            // Message Editor Field
            item {
                OutlinedTextField(
                    value = uiState.messageText,
                    onValueChange = { viewModel.onMessageChange(it) },
                    label = { Text("Message Body (supports {name}, {company})") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    supportingText = {
                        Text("${uiState.messageText.length} characters • ${uiState.selectedContactIds.size} recipients", color = BentoTextSecondary)
                    }
                )
            }

            // Quick Variable Insertion Chips
            item {
                VariableChipRow(
                    onVariableSelected = { variable ->
                        viewModel.insertVariable(variable)
                    }
                )
            }

            // Media Attachment
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Image,
                                contentDescription = null,
                                tint = BentoPurplePrimary
                            )
                            Column {
                                Text(
                                    text = if (uiState.mediaUri != null) "Media Attached" else "Attach Media (Optional)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BentoTextPrimary
                                )
                                Text(
                                    text = if (uiState.mediaUri != null) "Image ready to send with message" else "Select image from storage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary
                                )
                            }
                        }

                        if (uiState.mediaUri != null) {
                            IconButton(onClick = { viewModel.setMediaAttachment(null, null) }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Remove Media", tint = BentoAlertText)
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BentoSecondaryContainer,
                                modifier = Modifier.clickable { mediaPickerLauncher.launch("image/*") }
                            ) {
                                Text(
                                    text = "Browse",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BentoPurpleDeep,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Send Method Selection (Mode A vs Mode B)
            item {
                Text(
                    text = "Delivery Method",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = BentoPurpleDeep
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mode A Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.onSendMethodChange(SendMethod.DIRECT_INTENT) },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            width = if (uiState.sendMethod == SendMethod.DIRECT_INTENT) 2.dp else 1.dp,
                            color = if (uiState.sendMethod == SendMethod.DIRECT_INTENT) BentoPurplePrimary else BentoBorder.copy(alpha = 0.6f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (uiState.sendMethod == SendMethod.DIRECT_INTENT)
                                BentoPurpleContainer.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Send, contentDescription = null, tint = BentoPurpleDeep)
                                if (uiState.sendMethod == SendMethod.DIRECT_INTENT) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BentoPurplePrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("WhatsApp Intent", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BentoTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Uses standard WhatsApp App queue. No API key needed.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = BentoTextSecondary
                            )
                        }
                    }

                    // Mode B Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.onSendMethodChange(SendMethod.CLOUD_API) },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            width = if (uiState.sendMethod == SendMethod.CLOUD_API) 2.dp else 1.dp,
                            color = if (uiState.sendMethod == SendMethod.CLOUD_API) BentoPurplePrimary else BentoBorder.copy(alpha = 0.6f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (uiState.sendMethod == SendMethod.CLOUD_API)
                                BentoPurpleContainer.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = BentoPurpleDeep)
                                if (uiState.sendMethod == SendMethod.CLOUD_API) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BentoPurplePrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Cloud API", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BentoTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Official Meta WhatsApp Business Cloud API with Phone ID.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = BentoTextSecondary
                            )
                        }
                    }
                }
            }

            // Recipient Selection Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Target Recipients (${uiState.selectedContactIds.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BentoPurpleDeep
                        )
                        if (uiState.nonOptedInCount > 0) {
                            Text(
                                text = "⚠️ ${uiState.nonOptedInCount} non-opted-in contacts in selection",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoAlertText
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showRecipientSelectDialog = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.People, contentDescription = null, modifier = Modifier.size(16.dp), tint = BentoPurplePrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Select (${uiState.selectedContactIds.size})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = BentoPurplePrimary)
                    }
                }
            }

            // Group Quick Selection Chips
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = false,
                        onClick = { viewModel.selectAll(enforceOptIn = uiState.settings.enforceOptInOnly) },
                        label = { Text("Select All Opted-In", fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = BentoTertiaryContainer,
                            labelColor = BentoPurpleDeep
                        )
                    )

                    uiState.groups.forEach { group ->
                        FilterChip(
                            selected = uiState.targetGroup == group.name,
                            onClick = { viewModel.selectByGroup(group.name, enforceOptIn = uiState.settings.enforceOptInOnly) },
                            label = { Text("+ ${group.name}", fontWeight = FontWeight.SemiBold) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = BentoSecondaryContainer,
                                labelColor = BentoPurpleDeep,
                                selectedContainerColor = BentoPurpleDeep,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    if (uiState.selectedContactIds.isNotEmpty()) {
                        FilterChip(
                            selected = false,
                            onClick = { viewModel.clearSelection() },
                            label = { Text("Clear Selection", fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = BentoAlertBg,
                                labelColor = BentoAlertText
                            )
                        )
                    }
                }
            }

            // Live Personalized Preview Box
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = BentoSecondaryContainer.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = BentoPurplePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Live Personalized Preview:",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BentoPurpleDeep
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.previewText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BentoTextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Error display
            uiState.error?.let { err ->
                item {
                    Text(
                        text = "Error: $err",
                        color = BentoAlertText,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Primary Launch Button
            item {
                Button(
                    onClick = {
                        if (uiState.messageText.isBlank()) {
                            Toast.makeText(context, "Please enter message text", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (uiState.selectedContactIds.isEmpty()) {
                            Toast.makeText(context, "Please select at least 1 contact", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        showPreviewConfirmationDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary)
                ) {
                    if (uiState.isCreating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.Filled.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Review & Launch Campaign (${uiState.selectedContactIds.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // Template Picker Dialog
    if (showTemplatePicker) {
        AlertDialog(
            onDismissRequest = { showTemplatePicker = false },
            title = { Text("Select Message Template", fontWeight = FontWeight.Bold, color = BentoPurpleDeep) },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.templates, key = { it.id }) { template ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.applyTemplate(template)
                                    showTemplatePicker = false
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = BentoSecondaryContainer.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = template.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BentoTextPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = BentoPurpleLight
                                    ) {
                                        Text(
                                            text = template.category,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BentoPurpleDeep,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = template.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTemplatePicker = false }) {
                    Text("Close", color = BentoPurpleDeep)
                }
            }
        )
    }

    // Recipient Selection Dialog
    if (showRecipientSelectDialog) {
        AlertDialog(
            onDismissRequest = { showRecipientSelectDialog = false },
            title = { Text("Select Recipients", fontWeight = FontWeight.Bold, color = BentoPurpleDeep) },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(uiState.allContacts, key = { it.id }) { contact ->
                        val isSelected = uiState.selectedContactIds.contains(contact.id)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleContactSelection(contact.id) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) BentoPurpleContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, if (isSelected) BentoPurplePrimary else BentoBorder.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { viewModel.toggleContactSelection(contact.id) },
                                    colors = CheckboxDefaults.colors(checkedColor = BentoPurplePrimary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(contact.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BentoTextPrimary)
                                        OptInBadge(isOptedIn = contact.isOptedIn)
                                    }
                                    Text(contact.phoneNumber, style = MaterialTheme.typography.bodySmall, color = BentoTextSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showRecipientSelectDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Done (${uiState.selectedContactIds.size})", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecipientSelectDialog = false }) {
                    Text("Cancel", color = BentoPurpleDeep)
                }
            }
        )
    }

    // Review & Launch Confirmation Dialog
    if (showPreviewConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showPreviewConfirmationDialog = false },
            title = { Text("Confirm Campaign Launch", fontWeight = FontWeight.Bold, color = BentoPurpleDeep) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "You are about to launch \"${uiState.campaignName.ifBlank { "Personalized Campaign" }}\" to ${uiState.selectedContactIds.size} recipient(s).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BentoTextPrimary
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BentoSecondaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Sample Message Preview:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BentoPurpleDeep)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(uiState.previewText, style = MaterialTheme.typography.bodySmall, color = BentoTextPrimary)
                        }
                    }

                    if (uiState.sendMethod == SendMethod.DIRECT_INTENT) {
                        Text(
                            text = "ℹ️ Mode: WhatsApp Intent queue. You will review and confirm each message in WhatsApp.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextSecondary
                        )
                    } else {
                        Text(
                            text = "ℹ️ Mode: WhatsApp Cloud API. Messages will be sent through your configured Meta Business account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextSecondary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPreviewConfirmationDialog = false
                        viewModel.launchCampaign { campaignId, sendMethod ->
                            if (sendMethod == SendMethod.DIRECT_INTENT) {
                                onNavigateToBatchSender(campaignId)
                            } else {
                                onNavigateToCampaignDetail(campaignId)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Start Sending", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPreviewConfirmationDialog = false }) {
                    Text("Cancel", color = BentoPurpleDeep)
                }
            }
        )
    }
}
