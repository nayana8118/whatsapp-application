package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppDatabase
import com.example.data.repository.CampaignRepository
import com.example.data.repository.ContactRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.TemplateRepository
import com.example.ui.campaign.BatchSenderScreen
import com.example.ui.campaign.BatchSenderViewModel
import com.example.ui.campaign.CampaignDetailScreen
import com.example.ui.campaign.CampaignHistoryScreen
import com.example.ui.campaign.CampaignViewModel
import com.example.ui.campaign.CreateCampaignScreen
import com.example.ui.campaign.CreateCampaignViewModel
import com.example.ui.contacts.ContactsScreen
import com.example.ui.contacts.ContactsViewModel
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.navigation.Screen
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import com.example.ui.templates.TemplatesScreen
import com.example.ui.templates.TemplatesViewModel
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary

@Composable
fun WhatsBulkApp() {
    val context = LocalContext.current
    val navController = rememberNavController()

    // Initialize Database & Repositories
    val database = remember { AppDatabase.getDatabase(context) }
    val cloudApiClient = remember { com.example.service.WhatsAppCloudApiClient() }
    val contactRepository = remember { ContactRepository(database.contactDao(), context) }
    val campaignRepository = remember { CampaignRepository(database.campaignDao(), database.contactDao(), cloudApiClient) }
    val templateRepository = remember { TemplateRepository(database.templateDao()) }
    val settingsRepository = remember { SettingsRepository(database.settingsDao()) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isTopLevelDestination = Screen.bottomNavItems.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = isTopLevelDestination,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NavigationBar(
                    containerColor = com.example.ui.theme.BentoSurfaceVariant,
                    contentColor = com.example.ui.theme.BentoTextPrimary
                ) {
                    Screen.bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            selected = selected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = com.example.ui.theme.BentoPurpleDeep,
                                selectedTextColor = com.example.ui.theme.BentoPurpleDeep,
                                indicatorColor = com.example.ui.theme.BentoPurpleContainer,
                                unselectedIconColor = com.example.ui.theme.BentoTextSecondary,
                                unselectedTextColor = com.example.ui.theme.BentoTextSecondary
                            )
                        )
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. Dashboard Screen
            composable(Screen.Dashboard.route) {
                val viewModel: DashboardViewModel = viewModel(
                    factory = DashboardViewModel.Factory(contactRepository, campaignRepository)
                )
                DashboardScreen(
                    viewModel = viewModel,
                    onCreateCampaignClick = { navController.navigate(Screen.CreateCampaign.route) },
                    onManageContactsClick = { navController.navigate(Screen.Contacts.route) },
                    onCampaignClick = { campaignId -> navController.navigate("campaign_detail/$campaignId") },
                    onViewAllCampaignsClick = { navController.navigate(Screen.Campaigns.route) }
                )
            }

            // 2. Contacts Screen
            composable(Screen.Contacts.route) {
                val viewModel: ContactsViewModel = viewModel(
                    factory = ContactsViewModel.Factory(contactRepository)
                )
                ContactsScreen(
                    viewModel = viewModel,
                    onCreateCampaignWithContacts = { contactIds ->
                        navController.navigate(Screen.CreateCampaign.route)
                    }
                )
            }

            // 3. Create Campaign Screen
            composable(Screen.CreateCampaign.route) {
                val viewModel: CreateCampaignViewModel = viewModel(
                    factory = CreateCampaignViewModel.Factory(
                        campaignRepository,
                        contactRepository,
                        templateRepository,
                        settingsRepository
                    )
                )
                CreateCampaignScreen(
                    viewModel = viewModel,
                    onNavigateToBatchSender = { campaignId ->
                        navController.navigate("batch_sender/$campaignId") {
                            popUpTo(Screen.CreateCampaign.route) { inclusive = true }
                        }
                    },
                    onNavigateToCampaignDetail = { campaignId ->
                        navController.navigate("campaign_detail/$campaignId") {
                            popUpTo(Screen.CreateCampaign.route) { inclusive = true }
                        }
                    }
                )
            }

            // 4. Campaign History Screen
            composable(Screen.Campaigns.route) {
                val viewModel: CampaignViewModel = viewModel(
                    factory = CampaignViewModel.Factory(campaignRepository, settingsRepository)
                )
                CampaignHistoryScreen(
                    viewModel = viewModel,
                    onCampaignClick = { campaignId -> navController.navigate("campaign_detail/$campaignId") },
                    onContinueSenderQueue = { campaignId -> navController.navigate("batch_sender/$campaignId") }
                )
            }

            // 5. Campaign Detail Screen
            composable(
                route = "campaign_detail/{campaignId}",
                arguments = listOf(navArgument("campaignId") { type = NavType.LongType })
            ) { backStackEntry ->
                val campaignId = backStackEntry.arguments?.getLong("campaignId") ?: 0L
                val viewModel: CampaignViewModel = viewModel(
                    factory = CampaignViewModel.Factory(campaignRepository, settingsRepository)
                )
                CampaignDetailScreen(
                    campaignId = campaignId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToBatchSender = { id -> navController.navigate("batch_sender/$id") }
                )
            }

            // 6. Batch Sender Queue Screen (Mode A)
            composable(
                route = "batch_sender/{campaignId}",
                arguments = listOf(navArgument("campaignId") { type = NavType.LongType })
            ) { backStackEntry ->
                val campaignId = backStackEntry.arguments?.getLong("campaignId") ?: 0L
                val viewModel: BatchSenderViewModel = viewModel(
                    factory = BatchSenderViewModel.Factory(campaignId, campaignRepository, settingsRepository)
                )
                BatchSenderScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // 7. Templates Screen
            composable(Screen.Templates.route) {
                val viewModel: TemplatesViewModel = viewModel(
                    factory = TemplatesViewModel.Factory(templateRepository)
                )
                TemplatesScreen(
                    viewModel = viewModel,
                    onUseTemplateInCampaign = { template ->
                        navController.navigate(Screen.CreateCampaign.route)
                    }
                )
            }

            // 8. Settings Screen
            composable(Screen.Settings.route) {
                val viewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(settingsRepository)
                )
                SettingsScreen(
                    viewModel = viewModel
                )
            }
        }
    }
}
