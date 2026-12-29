package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Contactless
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.SensorDoor
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FareMediaType
import com.example.data.model.GateSimulationResult
import com.example.data.model.Station
import com.example.ui.components.SampleTagBadge
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.StationCodeChip
import com.example.ui.components.TeachingSimulationPill
import com.example.ui.theme.PyLineTheme

@Composable
fun StationDetailScreen(
  station: Station,
  totalStations: Int,
  selectedMediaType: FareMediaType,
  lastSimulation: GateSimulationResult?,
  showBackButton: Boolean,
  onBack: () -> Unit,
  onSelectMediaType: (FareMediaType) -> Unit,
  onSimulateTapIn: () -> Unit,
  onSimulateTapOut: () -> Unit,
  onPreviousStation: () -> Unit,
  onNextStation: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (showBackButton) {
    BackHandler(onBack = onBack)
  }

  val semantic = PyLineTheme.semanticColors
  val isTerminus = station.order == 1 || station.order == totalStations
  val hasPrevious = station.order > 1
  val hasNext = station.order < totalStations

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp)
        .testTag("station_detail_screen"),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top navigation row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (showBackButton) {
              IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                  contentDescription = stringResource(R.string.detail_back_cd),
                )
              }
            }
            Text(
              text = stringResource(R.string.detail_stop_position, station.order, totalStations),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          TeachingSimulationPill()
        }
      }

      // Hero station identity card
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          tonalElevation = 2.dp,
        ) {
          Row(modifier = Modifier.fillMaxWidth()) {
            Box(
              modifier = Modifier
                .width(7.dp)
                .height(150.dp)
                .background(semantic.lineGold)
            )
            Column(
              modifier = Modifier
                .weight(1f)
                .padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                StationCodeChip(code = station.code, isTerminus = isTerminus)
                if (station.isSample) {
                  SampleTagBadge()
                }
              }

              Text(
                text = station.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = station.stationType,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                  modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline)
                )
                Text(
                  text = station.zoneHint,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Interchange connections
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SectionEyebrow(
              text = stringResource(R.string.detail_interchanges_title),
              accentColor = semantic.fareGate,
            )
            if (station.interchanges.isEmpty()) {
              Text(
                text = stringResource(R.string.detail_no_interchange),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              station.interchanges.forEach { link ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.SwapHoriz,
                    contentDescription = null,
                    tint = semantic.fareGate,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = link,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // AFC Teaching Summary
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = semantic.stationComputer,
              modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "AFC Teaching Focus",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = station.afcTeachingSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Conceptual Station AFC Hardware Layout
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionEyebrow(
            text = stringResource(R.string.detail_afc_equipment_title),
            accentColor = semantic.tvm,
          )
          Text(
            text = stringResource(R.string.detail_afc_equipment_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            EquipmentTile(
              icon = Icons.Outlined.SensorDoor,
              label = "Fare Gates",
              detail = "Entry/Exit array + SAM",
              accent = semantic.fareGate,
              modifier = Modifier.weight(1f),
            )
            EquipmentTile(
              icon = Icons.Outlined.ConfirmationNumber,
              label = "TVM Kiosks",
              detail = "Token issue & top-up",
              accent = semantic.tvm,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            EquipmentTile(
              icon = Icons.Outlined.Dns,
              label = "Station Computer",
              detail = "Local LAN & buffer",
              accent = semantic.stationComputer,
              modifier = Modifier.weight(1f),
            )
            EquipmentTile(
              icon = Icons.Outlined.SupportAgent,
              label = "Customer Desk",
              detail = "Adjustments & help",
              accent = semantic.fareMedia,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Interactive Tap-Through Flow Simulator
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.2.dp, semantic.fareMedia.copy(alpha = 0.4f)),
          tonalElevation = 1.dp,
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(semantic.fareMedia.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.Contactless,
                  contentDescription = null,
                  tint = semantic.fareMedia,
                  modifier = Modifier.size(18.dp),
                )
              }
              Column {
                Text(
                  text = stringResource(R.string.detail_simulator_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.detail_simulator_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FareMediaType.entries.forEach { mediaType ->
                val selected = mediaType == selectedMediaType
                FilterChip(
                  selected = selected,
                  onClick = { onSelectMediaType(mediaType) },
                  label = { Text(mediaType.shortLabel, maxLines = 1) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = semantic.fareMedia,
                    selectedLabelColor = Color.White,
                  ),
                  modifier = Modifier.testTag("media_chip_${mediaType.name.lowercase()}"),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onSimulateTapIn,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                  .weight(1f)
                  .testTag("simulate_tap_in_button"),
              ) {
                Text(stringResource(R.string.detail_simulate_tap_in))
              }
              OutlinedButton(
                onClick = onSimulateTapOut,
                modifier = Modifier
                  .weight(1f)
                  .testTag("simulate_tap_out_button"),
              ) {
                Text(stringResource(R.string.detail_simulate_tap_out))
              }
            }

            AnimatedVisibility(visible = lastSimulation != null) {
              lastSimulation?.let { result ->
                Surface(
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("simulation_result_card"),
                  shape = MaterialTheme.shapes.medium,
                  color = semantic.simSuccessBg,
                  border = BorderStroke(1.dp, semantic.simSuccessFg.copy(alpha = 0.25f)),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = semantic.simSuccessFg,
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = result.outcome,
                        style = MaterialTheme.typography.titleSmall,
                        color = semantic.simSuccessFg,
                      )
                    }
                    result.steps.forEach { step ->
                      Text(
                        text = step,
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.simSuccessFg.copy(alpha = 0.9f),
                      )
                    }
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Text(
                        text = result.samplePacket,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.padding(10.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Data verification disclaimer card
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          color = semantic.sampleBadgeBg,
          border = BorderStroke(1.dp, semantic.lineGold.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Outlined.WarningAmber,
              contentDescription = null,
              tint = semantic.sampleBadgeFg,
              modifier = Modifier
                .padding(top = 1.dp)
                .size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = stringResource(R.string.detail_verification_title),
                style = MaterialTheme.typography.titleSmall,
                color = semantic.sampleBadgeFg,
              )
              Text(
                text = station.verificationNote,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = semantic.sampleBadgeFg,
              )
              Text(
                text = stringResource(R.string.detail_verification_body),
                style = MaterialTheme.typography.bodySmall,
                color = semantic.sampleBadgeFg.copy(alpha = 0.9f),
              )
            }
          }
        }
      }

      // Previous / Next station navigation
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 18.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = onPreviousStation,
            enabled = hasPrevious,
            modifier = Modifier
              .weight(1f)
              .testTag("detail_prev_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.detail_prev_station))
          }
          OutlinedButton(
            onClick = onNextStation,
            enabled = hasNext,
            modifier = Modifier
              .weight(1f)
              .testTag("detail_next_button"),
          ) {
            Text(stringResource(R.string.detail_next_station))
            Spacer(Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EquipmentTile(
  icon: ImageVector,
  label: String,
  detail: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
        )
        Text(
          text = detail,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
    }
  }
}
