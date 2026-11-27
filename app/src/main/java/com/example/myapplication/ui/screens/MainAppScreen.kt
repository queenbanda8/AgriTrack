package com.example.myapplication.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.MainTab
import com.example.myapplication.ui.utils.ActivityStage

sealed class SubRoute {
    object None : SubRoute()
    object CreateSeason : SubRoute()
    data class SeasonDetails(val seasonId: String) : SubRoute()
    object ActivityStages : SubRoute()
    data class StageRecords(val stage: ActivityStage) : SubRoute()
    object Harvest : SubRoute()
    object RecordHarvest : SubRoute()
    object Sales : SubRoute()
    object RecordSale : SubRoute()
    object Reports : SubRoute()
    object Settings : SubRoute()
    object Help : SubRoute()
}

@Composable
fun MainAppScreen(viewModel: AgriTrackViewModel) {
    var subRoute by remember { mutableStateOf<SubRoute>(SubRoute.None) }
    var showAddModal by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.userMessage) {
        viewModel.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    // Hardware back button handling for sub-routes
    BackHandler(enabled = subRoute != SubRoute.None && (viewModel.seasons.isNotEmpty() || subRoute !is SubRoute.CreateSeason)) {
        subRoute = when (subRoute) {
            is SubRoute.ActivityStages, is SubRoute.Harvest, is SubRoute.Sales, is SubRoute.Reports -> SubRoute.SeasonDetails(viewModel.selectedSeasonId)
            is SubRoute.StageRecords -> SubRoute.ActivityStages
            is SubRoute.RecordHarvest -> SubRoute.Harvest
            is SubRoute.RecordSale -> SubRoute.Sales
            is SubRoute.SeasonDetails -> SubRoute.None
            is SubRoute.Settings, is SubRoute.Help -> SubRoute.None
            else -> SubRoute.None
        }
    }

    // Hardware back button handling for non-home main tabs
    BackHandler(enabled = subRoute == SubRoute.None && viewModel.currentTab != MainTab.HOME) {
        viewModel.currentTab = MainTab.HOME
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (subRoute == SubRoute.None) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = viewModel.currentTab == MainTab.HOME,
                        onClick = { 
                            subRoute = SubRoute.None
                            viewModel.currentTab = MainTab.HOME 
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = viewModel.currentTab == MainTab.SEASONS,
                        onClick = { 
                            subRoute = SubRoute.None
                            viewModel.currentTab = MainTab.SEASONS 
                        },
                        icon = { Icon(Icons.Default.Agriculture, contentDescription = "Seasons") },
                        label = { Text("Seasons") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { showAddModal = true },
                        icon = {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                        },
                        label = { Text("Add") }
                    )
                    NavigationBarItem(
                        selected = viewModel.currentTab == MainTab.REPORTS,
                        onClick = { 
                            subRoute = SubRoute.None
                            viewModel.currentTab = MainTab.REPORTS 
                        },
                        icon = { Icon(Icons.Default.Assessment, contentDescription = "Reports") },
                        label = { Text("Reports") }
                    )
                    NavigationBarItem(
                        selected = viewModel.currentTab == MainTab.PROFILE,
                        onClick = { 
                            subRoute = SubRoute.None
                            viewModel.currentTab = MainTab.PROFILE 
                        },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (subRoute != SubRoute.None) {
                when (val route = subRoute) {
                    is SubRoute.CreateSeason -> CreateSeasonScreen(viewModel = viewModel, onBack = { 
                        subRoute = SubRoute.None 
                    })
                    is SubRoute.SeasonDetails -> SeasonDetailsScreen(
                        viewModel = viewModel,
                        seasonId = route.seasonId,
                        onBack = { subRoute = SubRoute.None },
                        onNavigateToActivityStages = { subRoute = SubRoute.ActivityStages },
                        onNavigateToHarvest = { subRoute = SubRoute.Harvest },
                        onNavigateToSales = { subRoute = SubRoute.Sales },
                        onNavigateToReports = { subRoute = SubRoute.Reports }
                    )
                    is SubRoute.ActivityStages -> ActivityStagesScreen(
                        viewModel = viewModel,
                        seasonId = viewModel.selectedSeasonId,
                        onBack = { subRoute = SubRoute.SeasonDetails(viewModel.selectedSeasonId) },
                        onSelectStage = { stage -> subRoute = SubRoute.StageRecords(stage) }
                    )
                    is SubRoute.StageRecords -> StageRecordsScreen(
                        viewModel = viewModel,
                        seasonId = viewModel.selectedSeasonId,
                        stage = route.stage,
                        onBack = { subRoute = SubRoute.ActivityStages }
                    )
                    is SubRoute.Harvest -> HarvestScreen(viewModel = viewModel, onBack = { subRoute = SubRoute.SeasonDetails(viewModel.selectedSeasonId) }, onNavigateToRecordHarvest = { subRoute = SubRoute.RecordHarvest })
                    is SubRoute.RecordHarvest -> RecordHarvestScreen(viewModel = viewModel, onBack = { subRoute = SubRoute.Harvest })
                    is SubRoute.Sales -> SalesScreen(viewModel = viewModel, onBack = { subRoute = SubRoute.SeasonDetails(viewModel.selectedSeasonId) }, onNavigateToRecordSale = { subRoute = SubRoute.RecordSale })
                    is SubRoute.RecordSale -> RecordSaleScreen(viewModel = viewModel, onBack = { subRoute = SubRoute.Sales })
                    is SubRoute.Reports -> ReportsScreen(viewModel = viewModel, onBack = { subRoute = SubRoute.SeasonDetails(viewModel.selectedSeasonId) })
                    is SubRoute.Settings -> SettingsScreen(viewModel = viewModel, onBack = { subRoute = SubRoute.None; viewModel.currentTab = MainTab.PROFILE })
                    is SubRoute.Help -> HelpScreen(viewModel = viewModel, onBack = { subRoute = SubRoute.None; viewModel.currentTab = MainTab.PROFILE })
                    else -> {}
                }
            } else {
                when (viewModel.currentTab) {
                    MainTab.HOME -> HomeDashboardScreen(
                        viewModel = viewModel,
                        onNavigateToSeasonDetails = { subRoute = SubRoute.SeasonDetails(viewModel.selectedSeasonId) },
                        onOpenAddModal = { showAddModal = true },
                        onNavigateToCreateSeason = { subRoute = SubRoute.CreateSeason }
                    )
                    MainTab.SEASONS -> SeasonsScreen(
                        viewModel = viewModel,
                        onNavigateToCreateSeason = { subRoute = SubRoute.CreateSeason },
                        onNavigateToSeasonDetails = { id -> subRoute = SubRoute.SeasonDetails(id) }
                    )
                    MainTab.ADD -> {}
                    MainTab.REPORTS -> ReportsScreen(viewModel = viewModel, onBack = null)
                    MainTab.PROFILE -> ProfileScreen(
                        viewModel = viewModel,
                        onNavigateToSettings = { subRoute = SubRoute.Settings },
                        onNavigateToHelp = { subRoute = SubRoute.Help }
                    )
                }
            }

            if (showAddModal) {
                AddQuickActionModal(
                    onDismiss = { showAddModal = false },
                    onNavigateToAddExpense = { subRoute = SubRoute.ActivityStages },
                    onNavigateToAddActivity = { subRoute = SubRoute.ActivityStages },
                    onNavigateToRecordHarvest = { subRoute = SubRoute.RecordHarvest },
                    onNavigateToRecordSale = { subRoute = SubRoute.RecordSale },
                    onNavigateToCreateSeason = { subRoute = SubRoute.CreateSeason }
                )
            }
        }
    }
}
