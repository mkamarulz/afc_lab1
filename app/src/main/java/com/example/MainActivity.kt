package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.repository.AssetStationRepository
import com.example.ui.navigation.PyLineApp
import com.example.ui.theme.PyLineExplorerTheme
import com.example.ui.viewmodel.AfcOverviewViewModel
import com.example.ui.viewmodel.StationViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val stationRepository = AssetStationRepository(applicationContext)

    setContent {
      PyLineExplorerTheme {
        val afcViewModel: AfcOverviewViewModel = viewModel()
        val stationViewModel: StationViewModel = viewModel(
          factory = StationViewModel.Factory(stationRepository),
        )
        PyLineApp(
          afcViewModel = afcViewModel,
          stationViewModel = stationViewModel,
        )
      }
    }
  }
}
