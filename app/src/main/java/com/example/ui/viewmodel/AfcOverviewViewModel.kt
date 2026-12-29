package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.AfcDataFlow
import com.example.data.model.AfcGlossaryItem
import com.example.data.model.AfcNode
import com.example.data.model.AfcNodeId
import com.example.data.model.AfcScenario
import com.example.data.repository.AfcArchitectureRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AfcOverviewUiState(
  val nodes: List<AfcNode>,
  val allFlows: List<AfcDataFlow>,
  val glossary: List<AfcGlossaryItem>,
  val selectedNodeId: AfcNodeId = AfcNodeId.FARE_GATE,
  val selectedScenario: AfcScenario = AfcScenario.ALL,
  val animatePackets: Boolean = true,
) {
  val selectedNode: AfcNode
    get() = nodes.first { it.id == selectedNodeId }

  val activeFlows: List<AfcDataFlow>
    get() = allFlows.filter { flow ->
      selectedScenario in flow.scenarios
    }

  val connectedFlowsForSelectedNode: List<AfcDataFlow>
    get() = activeFlows.filter { flow ->
      flow.fromNode == selectedNodeId || flow.toNode == selectedNodeId
    }
}

class AfcOverviewViewModel(
  repository: AfcArchitectureRepository = AfcArchitectureRepository(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    AfcOverviewUiState(
      nodes = repository.nodes,
      allFlows = repository.flows,
      glossary = repository.glossary,
    )
  )
  val uiState: StateFlow<AfcOverviewUiState> = _uiState.asStateFlow()

  fun selectNode(nodeId: AfcNodeId) {
    _uiState.update { it.copy(selectedNodeId = nodeId) }
  }

  fun selectScenario(scenario: AfcScenario) {
    _uiState.update { state ->
      val nextNode = when (scenario) {
        AfcScenario.TOP_UP -> AfcNodeId.TVM
        AfcScenario.SYNC_CLEARING -> AfcNodeId.STATION_COMPUTER
        AfcScenario.TAP_IN, AfcScenario.TAP_OUT -> AfcNodeId.FARE_GATE
        AfcScenario.ALL -> state.selectedNodeId
      }
      state.copy(selectedScenario = scenario, selectedNodeId = nextNode)
    }
  }

  fun toggleAnimation() {
    _uiState.update { it.copy(animatePackets = !it.animatePackets) }
  }
}
