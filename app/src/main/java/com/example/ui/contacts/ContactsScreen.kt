package com.example.ui.contacts

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.ImportContacts
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Contact
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OptInBadge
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContactsScreen(
    viewModel: ContactsViewModel,
    onCreateCampaignWithContacts: (List<Long>) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddContactDialog by remember { mutableStateOf(false) }
    var contactToEdit by remember { mutableStateOf<Contact?>(null) }
    var showAddGroupDialog by remember { mutableStateOf(false) }
    var contactToDelete by remember { mutableStateOf<Contact?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.importContactsFromDevice()
        } else {
            Toast.makeText(context, "Contact permission denied. Cannot import device contacts.", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(message = it, duration = SnackbarDuration.Short)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Contacts (${uiState.contacts.size})",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = BentoPurpleDeep
                    )
                },
                actions = {
                    IconButton(onClick = {
                        val permission = Manifest.permission.READ_CONTACTS
                        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                            viewModel.importContactsFromDevice()
                        } else {
                            permissionLauncher.launch(permission)
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Filled.ImportContacts,
                            contentDescription = "Import from Phone",
                            tint = BentoPurpleDeep
                        )
                    }
                    IconButton(onClick = { showAddGroupDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.GroupAdd,
                            contentDescription = "Add Group",
                            tint = BentoPurpleDeep
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BentoBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddContactDialog = true },
                containerColor = BentoPurplePrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Contact")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BentoBackground,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Input
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                placeholder = { Text("Search by name, phone, or company...", color = BentoTextSecondary) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = BentoPurplePrimary) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear", tint = BentoTextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )

            // Group & Opt-in filter chips
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedGroupFilter == "All",
                    onClick = { viewModel.onGroupFilterChange("All") },
                    label = { Text("All (${uiState.totalCount})", fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BentoPurpleDeep,
                        selectedLabelColor = Color.White,
                        containerColor = BentoSecondaryContainer,
                        labelColor = BentoPurpleDeep
                    )
                )

                uiState.groups.forEach { group ->
                    FilterChip(
                        selected = uiState.selectedGroupFilter == group.name,
                        onClick = { viewModel.onGroupFilterChange(group.name) },
                        label = { Text(group.name, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoPurpleDeep,
                            selectedLabelColor = Color.White,
                            containerColor = BentoSecondaryContainer,
                            labelColor = BentoPurpleDeep
                        )
                    )
                }

                FilterChip(
                    selected = uiState.optInOnlyFilter,
                    onClick = { viewModel.onToggleOptInFilter() },
                    label = { Text("Opt-In Only (${uiState.optedInCount})", fontWeight = FontWeight.Bold) },
                    leadingIcon = {
                        if (uiState.optInOnlyFilter) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color.White
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BentoPurplePrimary,
                        selectedLabelColor = Color.White,
                        containerColor = BentoTertiaryContainer,
                        labelColor = BentoPurpleDeep
                    )
                )
            }

            // Selection Bar (Select All / Deselect All / Launch Campaign)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = { viewModel.selectAll() }) {
                        Text("Select All", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = BentoPurplePrimary)
                    }
                    if (uiState.selectedContactIds.isNotEmpty()) {
                        TextButton(onClick = { viewModel.deselectAll() }) {
                            Text("Deselect (${uiState.selectedContactIds.size})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = BentoAlertText)
                        }
                    }
                }

                if (uiState.selectedContactIds.isNotEmpty()) {
                    Button(
                        onClick = {
                            onCreateCampaignWithContacts(uiState.selectedContactIds.toList())
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Campaign (${uiState.selectedContactIds.size})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            if (uiState.isImporting) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = BentoPurplePrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Importing device contacts securely...", style = MaterialTheme.typography.bodyMedium, color = BentoTextSecondary)
                    }
                }
            } else if (uiState.contacts.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.Contacts,
                    title = "No Contacts Found",
                    subtitle = "Add contacts manually or import from your phone to start creating WhatsApp campaigns."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.contacts, key = { it.id }) { contact ->
                        ContactItemCard(
                            contact = contact,
                            isSelected = uiState.selectedContactIds.contains(contact.id),
                            onSelectToggle = { viewModel.toggleContactSelection(contact.id) },
                            onOptInToggle = { viewModel.toggleContactOptIn(contact.id, contact.isOptedIn) },
                            onEdit = { contactToEdit = contact },
                            onDelete = { contactToDelete = contact }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddContactDialog) {
        AddEditContactDialog(
            initialContact = null,
            groups = uiState.groups,
            onDismiss = { showAddContactDialog = false },
            onSave = {
                viewModel.saveContact(it)
                showAddContactDialog = false
            }
        )
    }

    contactToEdit?.let { contact ->
        AddEditContactDialog(
            initialContact = contact,
            groups = uiState.groups,
            onDismiss = { contactToEdit = null },
            onSave = {
                viewModel.saveContact(it)
                contactToEdit = null
            }
        )
    }

    contactToDelete?.let { contact ->
        AlertDialog(
            onDismissRequest = { contactToDelete = null },
            title = { Text("Delete Contact?", fontWeight = FontWeight.Bold, color = BentoPurpleDeep) },
            text = { Text("Are you sure you want to delete ${contact.name}? This will also remove them from pending campaigns.", color = BentoTextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteContact(contact)
                        contactToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoAlertBg, contentColor = BentoAlertText),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { contactToDelete = null }) {
                    Text("Cancel", color = BentoPurpleDeep)
                }
            }
        )
    }

    if (showAddGroupDialog) {
        var groupName by remember { mutableStateOf("") }
        var groupDesc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddGroupDialog = false },
            title = { Text("Create Contact Group", fontWeight = FontWeight.Bold, color = BentoPurpleDeep) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Group Name *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = groupDesc,
                        onValueChange = { groupDesc = it },
                        label = { Text("Description (Optional)") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (groupName.isNotBlank()) {
                            viewModel.addGroup(groupName.trim(), groupDesc.trim())
                            showAddGroupDialog = false
                        }
                    },
                    enabled = groupName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Create", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGroupDialog = false }) {
                    Text("Cancel", color = BentoPurpleDeep)
                }
            }
        )
    }
}

@Composable
fun ContactItemCard(
    contact: Contact,
    isSelected: Boolean,
    onSelectToggle: () -> Unit,
    onOptInToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onSelectToggle() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) BentoPurpleContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, if (isSelected) BentoPurplePrimary else BentoBorder.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onSelectToggle() },
                colors = CheckboxDefaults.colors(checkedColor = BentoPurplePrimary)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = BentoTextPrimary
                    )
                    OptInBadge(isOptedIn = contact.isOptedIn)
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        tint = BentoTextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = contact.phoneNumber,
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoTextSecondary
                    )
                }

                if (contact.company.isNotBlank() || contact.groupName.isNotBlank() || contact.customField.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BentoSecondaryContainer
                        ) {
                            Text(
                                text = contact.groupName,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = BentoPurpleDeep
                            )
                        }

                        if (contact.company.isNotBlank()) {
                            Text(
                                text = "• ${contact.company}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoTextSecondary
                            )
                        }

                        if (contact.customField.isNotBlank()) {
                            Text(
                                text = "[${contact.customField}]",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoPurplePrimary
                            )
                        }
                    }
                }
            }

            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit Contact",
                    tint = BentoPurplePrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete Contact",
                    tint = BentoAlertText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AddEditContactDialog(
    initialContact: Contact?,
    groups: List<com.example.data.model.ContactGroup>,
    onDismiss: () -> Unit,
    onSave: (Contact) -> Unit
) {
    var name by remember { mutableStateOf(initialContact?.name.orEmpty()) }
    var phone by remember { mutableStateOf(initialContact?.phoneNumber.orEmpty()) }
    var groupName by remember { mutableStateOf(initialContact?.groupName ?: if (groups.isNotEmpty()) groups.first().name else "General") }
    var company by remember { mutableStateOf(initialContact?.company.orEmpty()) }
    var customField by remember { mutableStateOf(initialContact?.customField.orEmpty()) }
    var isOptedIn by remember { mutableStateOf(initialContact?.isOptedIn ?: true) }
    var notes by remember { mutableStateOf(initialContact?.notes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialContact == null) "Add New Contact" else "Edit Contact", fontWeight = FontWeight.Bold, color = BentoPurpleDeep) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Contact Name *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("WhatsApp Phone (with Country Code) *") },
                        placeholder = { Text("+14155552671") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Group Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text("Company / Organization ({company})") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = customField,
                        onValueChange = { customField = it },
                        label = { Text("Custom Variable Value ({custom_field})") },
                        placeholder = { Text("e.g., Tier, Role, OrderID") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Marketing Consent / Opt-In", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Contact has granted permission to receive WhatsApp messages.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary
                            )
                        }
                        Switch(
                            checked = isOptedIn,
                            onCheckedChange = { isOptedIn = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = BentoPurplePrimary, checkedTrackColor = BentoPurpleContainer)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Internal Notes") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        val contact = (initialContact ?: Contact(name = "", phoneNumber = "")).copy(
                            name = name.trim(),
                            phoneNumber = phone.trim(),
                            groupName = groupName.ifBlank { "General" }.trim(),
                            company = company.trim(),
                            customField = customField.trim(),
                            isOptedIn = isOptedIn,
                            notes = notes.trim()
                        )
                        onSave(contact)
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = BentoPurplePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BentoPurpleDeep)
            }
        }
    )
}
