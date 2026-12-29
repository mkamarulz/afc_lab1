package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AfcDataFlow
import com.example.data.model.AfcGlossaryItem
import com.example.data.model.AfcNode
import com.example.data.model.AfcNodeId
import com.example.data.model.AfcScenario
import com.example.ui.components.AfcInteractiveDiagram
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.TeachingSimulationPill
import com.example.ui.theme.PyLineTheme
import com.example.ui.viewmodel.AfcOverviewUiState

@Composable
fun AfcOverviewScreen(
  uiState: AfcOverviewUiState,
  onSelectNode: (AfcNodeId) -> Unit,
  onSelectScenario: (AfcScenario) -> Unit,
  onToggleAnimation: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = PyLineTheme.semanticColors

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Editorial header & illustration
      item {
        AfcHeroHeader()
      }

      // Scenario filter chips
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SectionEyebrow(text = stringResource(R.string.afc_flow_filter_label))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AfcScenario.entries.forEach { scenario ->
              val selected = scenario == uiState.selectedScenario
              FilterChip(
                selected = selected,
                onClick = { onSelectScenario(scenario) },
                label = {
                  Text(
                    text = scenario.label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.testTag("scenario_chip_${scenario.name.lowercase()}"),
              )
            }
          }
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(
              text = uiState.selectedScenario.summary,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
          }
        }
      }

      // Interactive 4-layer diagram
      item {
        AfcInteractiveDiagram(
          nodes = uiState.nodes,
          allFlows = uiState.allFlows,
          activeFlows = uiState.activeFlows,
          selectedNodeId = uiState.selectedNodeId,
          animatePackets = uiState.animatePackets,
          onSelectNode = onSelectNode,
          onToggleAnimation = onToggleAnimation,
        )
      }

      // Selected component inspector card
      item {
        AnimatedContent(
          targetState = uiState.selectedNode,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "node_inspector",
        ) { node ->
          AfcNodeInspectorCard(
            node = node,
            accentColor = semantic.nodeColor(node.id),
          )
        }
      }

      // Connected data flows for the selected node
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionEyebrow(
            text = stringResource(R.string.afc_key_flows_title),
            accentColor = semantic.nodeColor(uiState.selectedNodeId),
          )
          if (uiState.connectedFlowsForSelectedNode.isEmpty()) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Text(
                text = "No flows involve ${uiState.selectedNode.title} in the \"${uiState.selectedScenario.label}\" scenario. Switch to \"All Flows\" or pick a highlighted node.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp),
              )
            }
          } else {
            uiState.connectedFlowsForSelectedNode.forEach { flow ->
              DataFlowRowCard(
                flow = flow,
                fromAccent = semantic.nodeColor(flow.fromNode),
                toAccent = semantic.nodeColor(flow.toNode),
              )
            }
          }
        }
      }

      // Glossary section header
      item {
        Spacer(Modifier.height(4.dp))
        SectionEyebrow(text = stringResource(R.string.afc_glossary_title))
      }

      items(uiState.glossary, key = { it.acronym }) { glossaryItem ->
        GlossaryCard(item = glossaryItem)
      }

      // Bottom disclaimer footer
      item {
        Text(
          text = stringResource(R.string.teaching_simulation_notice),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        )
      }
    }
  }
}

@Composable
private fun AfcHeroHeader() {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_afc_hero_1798453379655)
  } else {
    null
  }
  val primary = MaterialTheme.colorScheme.primary
  val lineGold = PyLineTheme.semanticColors.lineGold

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      TeachingSimulationPill()
      Text(
        text = "PY LINE · AFC 101",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = stringResource(R.string.afc_screen_title),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = stringResource(R.string.afc_screen_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      tonalElevation = 1.dp,
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 7.5f),
      ) {
        AsyncImage(
          model = R.drawable.img_afc_hero_1798453379655,
          contentDescription = stringResource(R.string.detail_hero_cd),
          placeholder = previewPainter,
          error = previewPainter,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Transparent,
                  primary.copy(alpha = 0.08f),
                  primary.copy(alpha = 0.65f),
                )
              )
            )
        )
        Row(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(width = 4.dp, height = 28.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(lineGold)
          )
          Text(
            text = "From NFC tap to central clearing — explore every layer below.",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
          )
        }
      }
    }
  }
}

@Composable
private fun AfcNodeInspectorCard(
  node: AfcNode,
  accentColor: Color,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("afc_inspector_card"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
    tonalElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        ) {
          Text(
            text = node.shortCode,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = node.layerLabel,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
          )
          Text(
            text = node.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Text(
        text = node.roleSummary,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Key responsibilities
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Core Responsibilities",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        node.keyResponsibilities.forEach { responsibility ->
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.CheckCircle,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp),
            )
            Text(
              text = responsibility,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Interfaces & offline resilience
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          modifier = Modifier.weight(1f),
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
          Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Memory,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Interfaces",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            node.hardwareInterfaces.forEach { item ->
              Text(
                text = "• $item",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
      ) {
        Row(
          modifier = Modifier.padding(11.dp),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.WifiOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
              .padding(top = 2.dp)
              .size(16.dp),
          )
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Offline / Degraded Mode",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = node.offlineBehavior,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Sample payload console block
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.onSurface,
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.DataObject,
              contentDescription = null,
              tint = PyLineTheme.semanticColors.lineGold,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "CONCEPTUAL SAMPLE PAYLOAD",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            )
          }
          Text(
            text = node.samplePayload,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.surface,
          )
        }
      }
    }
  }
}

@Composable
private fun DataFlowRowCard(
  flow: AfcDataFlow,
  fromAccent: Color,
  toAccent: Color,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FlowEndpointPill(flow.fromNode.shortCode, fromAccent)
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = "to",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          FlowEndpointPill(flow.toNode.shortCode, toAccent)
        }
        Text(
          text = if (flow.isPolicyFeed) "POLICY FEED" else "TRANSACTION",
          style = MaterialTheme.typography.labelSmall,
          color = if (flow.isPolicyFeed) {
            PyLineTheme.semanticColors.stationComputer
          } else {
            PyLineTheme.semanticColors.fareGate
          },
        )
      }
      Text(
        text = flow.label,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = flow.detail,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = flow.protocolHint,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
      )
    }
  }
}

@Composable
private fun FlowEndpointPill(
  code: String,
  color: Color,
) {
  Row(
    modifier = Modifier
      .clip(RoundedCornerShape(6.dp))
      .background(color.copy(alpha = 0.14f))
      .padding(horizontal = 7.dp, vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(
      modifier = Modifier
        .size(6.dp)
        .clip(CircleShape)
        .background(color)
    )
    Text(
      text = code,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = color,
    )
  }
}

@Composable
private fun GlossaryCard(item: AfcGlossaryItem) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .background(MaterialTheme.colorScheme.primaryContainer)
          .padding(horizontal = 8.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = item.acronym,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = item.term,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = item.definition,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
