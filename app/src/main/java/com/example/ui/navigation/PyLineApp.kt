package com.example.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.AfcOverviewScreen
import com.example.ui.screens.StationDetailScreen
import com.example.ui.screens.StationListScreen
import com.example.ui.viewmodel.AfcOverviewViewModel
import com.example.ui.viewmodel.StationViewModel

enum class AppDestination(
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  AFC_SYSTEM(
    labelRes = R.string.nav_afc_system,
    selectedIcon = Icons.Filled.AccountTree,
    unselectedIcon = Icons.Outlined.AccountTree,
    testTag = "nav_afc_system",
  ),
  STATIONS(
    labelRes = R.string.nav_stations,
    selectedIcon = Icons.Filled.Train,
    unselectedIcon = Icons.Outlined.Train,
    testTag = "nav_stations",
  ),
}

@Composable
fun PyLineApp(
  afcViewModel: AfcOverviewViewModel,
  stationViewModel: StationViewModel,
) {
  val afcUiState by afcViewModel.uiState.collectAsStateWithLifecycle()
  val stationUiState by stationViewModel.uiState.collectAsStateWithLifecycle()
  var currentTab by rememberSaveable { mutableStateOf(AppDestination.AFC_SYSTEM) }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    val useRail = maxWidth >= 600.dp
    val useSplitPane = maxWidth >= 840.dp

    if (useRail) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
      ) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
          AppDestination.entries.forEach { destination ->
            val selected = destination == currentTab
            NavigationRailItem(
              selected = selected,
              onClick = { currentTab = destination },
              icon = {
                Icon(
                  imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                  contentDescription = stringResource(destination.labelRes),
                )
              },
              label = { Text(stringResource(destination.labelRes)) },
              modifier = Modifier.testTag(destination.testTag),
            )
          }
        }
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          Crossfade(targetState = currentTab, label = "rail_tabs") { tab ->
            when (tab) {
              AppDestination.AFC_SYSTEM -> AfcOverviewScreen(
                uiState = afcUiState,
                onSelectNode = afcViewModel::selectNode,
                onSelectScenario = afcViewModel::selectScenario,
                onToggleAnimation = afcViewModel::toggleAnimation,
              )

              AppDestination.STATIONS -> {
                if (useSplitPane) {
                  Row(modifier = Modifier.fillMaxSize()) {
                    StationListScreen(
                      uiState = stationUiState,
                      onSearchQueryChange = stationViewModel::onSearchQueryChanged,
                      onClearSearch = stationViewModel::clearSearch,
                      onStationClick = { stationViewModel.selectStation(it) },
                      onRetry = stationViewModel::loadStations,
                      modifier = Modifier.weight(0.46f),
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val selectedStation = stationUiState.selectedStation
                      ?: stationUiState.allStations.firstOrNull()
                    Box(
                      modifier = Modifier.weight(0.54f),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (selectedStation != null) {
                        StationDetailScreen(
                          station = selectedStation,
                          totalStations = stationUiState.totalStations,
                          selectedMediaType = stationUiState.selectedMediaType,
                          lastSimulation = stationUiState.lastSimulation,
                          showBackButton = false,
                          onBack = {},
                          onSelectMediaType = stationViewModel::selectMediaType,
                          onSimulateTapIn = {
                            if (stationUiState.selectedStation == null) {
                              stationViewModel.selectStation(selectedStation.code)
                            }
                            stationViewModel.simulateGatePass(isTapIn = true)
                          },
                          onSimulateTapOut = {
                            if (stationUiState.selectedStation == null) {
                              stationViewModel.selectStation(selectedStation.code)
                            }
                            stationViewModel.simulateGatePass(isTapIn = false)
                          },
                          onPreviousStation = {
                            stationViewModel.selectStation(selectedStation.code)
                            stationViewModel.navigateAdjacentStation(-1)
                          },
                          onNextStation = {
                            stationViewModel.selectStation(selectedStation.code)
                            stationViewModel.navigateAdjacentStation(1)
                          },
                        )
                      }
                    }
                  }
                } else {
                  val selected = stationUiState.selectedStation
                  if (selected != null) {
                    StationDetailScreen(
                      station = selected,
                      totalStations = stationUiState.totalStations,
                      selectedMediaType = stationUiState.selectedMediaType,
                      lastSimulation = stationUiState.lastSimulation,
                      showBackButton = true,
                      onBack = { stationViewModel.selectStation(null) },
                      onSelectMediaType = stationViewModel::selectMediaType,
                      onSimulateTapIn = { stationViewModel.simulateGatePass(isTapIn = true) },
                      onSimulateTapOut = { stationViewModel.simulateGatePass(isTapIn = false) },
                      onPreviousStation = { stationViewModel.navigateAdjacentStation(-1) },
                      onNextStation = { stationViewModel.navigateAdjacentStation(1) },
                    )
                  } else {
                    StationListScreen(
                      uiState = stationUiState,
                      onSearchQueryChange = stationViewModel::onSearchQueryChanged,
                      onClearSearch = stationViewModel::clearSearch,
                      onStationClick = { stationViewModel.selectStation(it) },
                      onRetry = stationViewModel::loadStations,
                    )
                  }
                }
              }
            }
          }
        }
      }
    } else {
      val selectedDetail = stationUiState.selectedStation
      val hideBottomBar = currentTab == AppDestination.STATIONS && selectedDetail != null

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!hideBottomBar) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              windowInsets = WindowInsets.navigationBars,
            ) {
              AppDestination.entries.forEach { destination ->
                val selected = destination == currentTab
                NavigationBarItem(
                  selected = selected,
                  onClick = { currentTab = destination },
                  icon = {
                    Icon(
                      imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                      contentDescription = stringResource(destination.labelRes),
                    )
                  },
                  label = { Text(stringResource(destination.labelRes)) },
                  modifier = Modifier.testTag(destination.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Crossfade(
          targetState = currentTab,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          label = "bottom_tabs",
        ) { tab ->
          when (tab) {
            AppDestination.AFC_SYSTEM -> AfcOverviewScreen(
              uiState = afcUiState,
              onSelectNode = afcViewModel::selectNode,
              onSelectScenario = afcViewModel::selectScenario,
              onToggleAnimation = afcViewModel::toggleAnimation,
            )

            AppDestination.STATIONS -> {
              if (selectedDetail != null) {
                StationDetailScreen(
                  station = selectedDetail,
                  totalStations = stationUiState.totalStations,
                  selectedMediaType = stationUiState.selectedMediaType,
                  lastSimulation = stationUiState.lastSimulation,
                  showBackButton = true,
                  onBack = { stationViewModel.selectStation(null) },
                  onSelectMediaType = stationViewModel::selectMediaType,
                  onSimulateTapIn = { stationViewModel.simulateGatePass(isTapIn = true) },
                  onSimulateTapOut = { stationViewModel.simulateGatePass(isTapIn = false) },
                  onPreviousStation = { stationViewModel.navigateAdjacentStation(-1) },
                  onNextStation = { stationViewModel.navigateAdjacentStation(1) },
                )
              } else {
                StationListScreen(
                  uiState = stationUiState,
                  onSearchQueryChange = stationViewModel::onSearchQueryChanged,
                  onClearSearch = stationViewModel::clearSearch,
                  onStationClick = { stationViewModel.selectStation(it) },
                  onRetry = stationViewModel::loadStations,
                )
              }
            }
          }
        }
      }
    }
  }
}
