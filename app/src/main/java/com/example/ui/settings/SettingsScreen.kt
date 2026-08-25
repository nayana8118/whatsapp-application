package com.example.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppSettings
import com.example.ui.theme.BentoAlertBg
import com.example.ui.theme.BentoAlertText
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurpleDeep
import com.example.ui.theme.BentoPurplePrimary
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoTertiaryContainer
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusRead
import com.example.ui.theme.StatusSent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var phoneNumberId by remember(uiState.settings) { mutableStateOf(uiState.settings.cloudApiPhoneNumberId) }
    var accessToken by remember(uiState.settings) { mutableStateOf(uiState.settings.cloudApiAccessToken) }
    var wabaId by remember(uiState.settings) { mutableStateOf(uiState.settings.cloudApiWabaId) }
    var delaySeconds by remember(uiState.settings) { mutableFloatStateOf(uiState.settings.defaultDelaySeconds.toFloat()) }
    var enforceOptIn by remember(uiState.settings) { mutableStateOf(uiState.settings.enforceOptInOnly) }
    var preferBusiness by remember(uiState.settings) { mutableStateOf(uiState.settings.useWhatsAppBusinessIfAvailable) }
    var dailyLimit by remember(uiState.settings) { mutableStateOf(uiState.settings.dailySendLimit.toString()) }

    var showToken by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            snackbarHostState.showSnackbar("Settings saved successfully")
            viewModel.clearSavedNotification()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings & Compliance",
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
            // Anti-Spam Safeguards & Delays
            item {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Safety & Anti-Spam Throttling",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = BentoPurpleDeep
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Speed, contentDescription = null, tint = BentoPurplePrimary)
                            Text("Inter-Message Delay (Pacing)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BentoTextPrimary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Current delay: ${delaySeconds.toInt()} seconds between messages. Helps prevent triggering WhatsApp rate limits.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextSecondary
                        )
                        Slider(
                            value = delaySeconds,
                            onValueChange = { delaySeconds = it },
                            valueRange = 1f..15f,
                            steps = 13,
                            colors = SliderDefaults.colors(
                                thumbColor = BentoPurplePrimary,
                                activeTrackColor = BentoPurplePrimary,
                                inactiveTrackColor = BentoPurpleContainer
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enforce Opt-In Only", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BentoTextPrimary)
                                Text(
                                    "Automatically exclude non-consented contacts from campaigns",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary
                                )
                            }
                            Switch(
                                checked = enforceOptIn,
                                onCheckedChange = { enforceOptIn = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = BentoPurplePrimary, checkedTrackColor = BentoPurpleContainer)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Prefer WhatsApp Business App", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BentoTextPrimary)
                                Text(
                                    "Route intents through WhatsApp Business if installed on this device",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary
                                )
                            }
                            Switch(
                                checked = preferBusiness,
                                onCheckedChange = { preferBusiness = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = BentoPurplePrimary, checkedTrackColor = BentoPurpleContainer)
                            )
                        }
                    }
                }
            }

            // WhatsApp Cloud API Section (Mode B)
            item {
                Text(
                    text = "WhatsApp Business Cloud API (Mode B)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = BentoPurpleDeep
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Meta Graph API Credentials",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = BentoTextPrimary
                        )
                        Text(
                            text = "Credentials are stored securely in local app storage and used exclusively to communicate with https://graph.facebook.com/v19.0/.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextSecondary
                        )

                        OutlinedTextField(
                            value = phoneNumberId,
                            onValueChange = { phoneNumberId = it },
                            label = { Text("Phone Number ID") },
                            placeholder = { Text("e.g. 109876543210987") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = accessToken,
                            onValueChange = { accessToken = it },
                            label = { Text("Permanent / System User Access Token") },
                            placeholder = { Text("EAAB...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showToken = !showToken }) {
                                    Icon(
                                        imageVector = if (showToken) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = "Toggle token visibility",
                                        tint = BentoTextSecondary
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = wabaId,
                            onValueChange = { wabaId = it },
                            label = { Text("WhatsApp Business Account ID (Optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.testCloudApiConnection(phoneNumberId.trim(), accessToken.trim())
                                },
                                enabled = !uiState.isTestingApi && phoneNumberId.isNotBlank() && accessToken.isNotBlank(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (uiState.isTestingApi) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = BentoPurplePrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Testing...", color = BentoPurplePrimary)
                                } else {
                                    Icon(Icons.Filled.Cloud, contentDescription = null, modifier = Modifier.size(16.dp), tint = BentoPurplePrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Test Connection", color = BentoPurplePrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Test API Result Banner
                        uiState.testApiResult?.let { result ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (uiState.testApiSuccess == true) BentoSecondaryContainer else BentoAlertBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (uiState.testApiSuccess == true) Icons.Filled.CheckCircle else Icons.Filled.Error,
                                        contentDescription = null,
                                        tint = if (uiState.testApiSuccess == true) BentoPurpleDeep else BentoAlertText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = result,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (uiState.testApiSuccess == true) BentoPurpleDeep else BentoAlertText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // WhatsApp Policy & Guidelines Card
            item {
                Text(
                    text = "Policy & Compliance Reference",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = BentoPurpleDeep
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoSecondaryContainer),
                    border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = BentoPurpleDeep)
                            Text("Best Practices for Delivery", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BentoPurpleDeep)
                        }

                        Text(
                            text = "1. Explicit Opt-In: Always acquire documented opt-in consent before sending marketing messages.\n" +
                                    "2. Respect Opt-Outs: If a contact asks to stop receiving messages, toggle off their opt-in immediately.\n" +
                                    "3. Personalized Content: Use {name} and {company} tags to keep messages relevant and avoid generic blast appearance.\n" +
                                    "4. Rate Limits: Avoid rapid successive sends. Maintain a 3-5s pause between recipient chats in Mode A to protect account reputation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Save Settings Button
            item {
                Button(
                    onClick = {
                        val newSettings = uiState.settings.copy(
                            cloudApiPhoneNumberId = phoneNumberId.trim(),
                            cloudApiAccessToken = accessToken.trim(),
                            cloudApiWabaId = wabaId.trim(),
                            defaultDelaySeconds = delaySeconds.toInt(),
                            enforceOptInOnly = enforceOptIn,
                            useWhatsAppBusinessIfAvailable = preferBusiness,
                            dailySendLimit = dailyLimit.toIntOrNull() ?: 200
                        )
                        viewModel.updateSettings(newSettings)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary)
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save All Settings", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}
