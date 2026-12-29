package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Station
import com.example.ui.components.SampleDataBanner
import com.example.ui.components.SampleTagBadge
import com.example.ui.components.StationCodeChip
import com.example.ui.components.TeachingSimulationPill
import com.example.ui.theme.PyLineTheme
import com.example.ui.viewmodel.StationDataState
import com.example.ui.viewmodel.StationUiState

@Composable
fun StationListScreen(
  uiState: StationUiState,
  onSearchQueryChange: (String) -> Unit,
  onClearSearch: () -> Unit,
  onStationClick: (String) -> Unit,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp)
        .padding(horizontal = 16.dp),
    ) {
      Spacer(Modifier.height(14.dp))

      // Editorial header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        TeachingSimulationPill()
        Text(
          text = "ASSETS / STATIONS.JSON",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(Modifier.height(10.dp))

      Text(
        text = stringResource(R.string.stations_screen_title),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = stringResource(R.string.stations_screen_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(Modifier.height(12.dp))

      SampleDataBanner(
        text = uiState.datasetDisclaimer ?: stringResource(R.string.sample_data_banner),
      )

      Spacer(Modifier.height(12.dp))

      // Search input
      OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("station_search_input"),
        placeholder = {
          Text(
            text = stringResource(R.string.search_placeholder),
            style = MaterialTheme.typography.bodyLarge,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = {
          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(
              onClick = onClearSearch,
              modifier = Modifier.testTag("clear_search_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Clear,
                contentDescription = stringResource(R.string.search_clear_cd),
              )
            }
          }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = PyLineTheme.semanticColors.lineGold,
          unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
      )

      Spacer(Modifier.height(10.dp))

      // State body
      when (val state = uiState.dataState) {
        is StationDataState.Loading -> {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = PyLineTheme.semanticColors.lineGold)
          }
        }

        is StationDataState.Error -> {
          ErrorStationsState(
            message = state.message,
            onRetry = onRetry,
            modifier = Modifier.weight(1f),
          )
        }

        is StationDataState.Success -> {
          val filtered = uiState.filteredStations

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.station_count_format, filtered.size, uiState.totalStations),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "LINE ORDER",
              style = MaterialTheme.typography.labelSmall,
              color = PyLineTheme.semanticColors.lineGold,
            )
          }

          if (filtered.isEmpty()) {
            NoStationFoundState(
              query = uiState.searchQuery,
              onResetSearch = onClearSearch,
              modifier = Modifier.weight(1f),
            )
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("station_list"),
              contentPadding = PaddingValues(bottom = 24.dp),
            ) {
              itemsIndexed(
                items = filtered,
                key = { _, station -> station.code },
              ) { index, station ->
                val isFirstInFullLine = index == 0 && uiState.searchQuery.isBlank()
                val isLastInFullLine = index == filtered.lastIndex && uiState.searchQuery.isBlank()
                val isTerminus = station.order == 1 || station.order == uiState.totalStations
                val isSelected = station.code == uiState.selectedStationCode

                StationTimelineRow(
                  station = station,
                  isFirst = isFirstInFullLine || (uiState.searchQuery.isNotBlank() && index == 0),
                  isLast = isLastInFullLine || (uiState.searchQuery.isNotBlank() && index == filtered.lastIndex),
                  isTerminus = isTerminus,
                  isSelected = isSelected,
                  onClick = { onStationClick(station.code) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StationTimelineRow(
  station: Station,
  isFirst: Boolean,
  isLast: Boolean,
  isTerminus: Boolean,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val semantic = PyLineTheme.semanticColors
  val surfaceColor = if (isSelected) {
    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
  } else {
    MaterialTheme.colorScheme.surface
  }
  val borderColor = if (isSelected) {
    semantic.lineGold
  } else {
    MaterialTheme.colorScheme.outlineVariant
  }
  val hasInterchange = station.interchanges.isNotEmpty()
  val bgColor = MaterialTheme.colorScheme.surface

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(IntrinsicSize.Min)
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Transit line spine column
    Canvas(
      modifier = Modifier
        .width(34.dp)
        .fillMaxHeight(),
    ) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val lineColor = semantic.lineGold

      if (!isFirst) {
        drawLine(
          color = lineColor,
          start = Offset(cx, 0f),
          end = Offset(cx, cy),
          strokeWidth = 4.dp.toPx(),
        )
      }
      if (!isLast) {
        drawLine(
          color = lineColor,
          start = Offset(cx, cy),
          end = Offset(cx, size.height),
          strokeWidth = 4.dp.toPx(),
        )
      }

      when {
        isTerminus -> {
          drawCircle(color = lineColor, radius = 9.5.dp.toPx(), center = Offset(cx, cy))
          drawCircle(color = bgColor, radius = 4.dp.toPx(), center = Offset(cx, cy))
        }
        hasInterchange -> {
          drawCircle(color = bgColor, radius = 8.5.dp.toPx(), center = Offset(cx, cy))
          drawCircle(
            color = lineColor,
            radius = 8.5.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 3.dp.toPx()),
          )
          drawCircle(color = lineColor, radius = 3.dp.toPx(), center = Offset(cx, cy))
        }
        else -> {
          drawCircle(color = bgColor, radius = 6.dp.toPx(), center = Offset(cx, cy))
          drawCircle(
            color = lineColor,
            radius = 6.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 2.6.dp.toPx()),
          )
        }
      }
    }

    // Clickable station card
    Surface(
      modifier = Modifier
        .weight(1f)
        .testTag("station_card_${station.code.lowercase()}")
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick),
      shape = MaterialTheme.shapes.medium,
      color = surfaceColor,
      border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, borderColor),
      tonalElevation = if (isSelected) 3.dp else 0.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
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
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )

          Text(
            text = "#${station.order} · ${station.stationType}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          if (hasInterchange) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(MaterialTheme.colorScheme.surfaceContainerLow)
                  .padding(horizontal = 7.dp, vertical = 3.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.SwapHoriz,
                  contentDescription = null,
                  tint = semantic.fareGate,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = if (station.interchanges.size == 1) {
                    "1 sample interchange note"
                  } else {
                    "${station.interchanges.size} sample interchange notes"
                  },
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        Icon(
          imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
          contentDescription = "Open ${station.name} details",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun NoStationFoundState(
  query: String,
  onResetSearch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_no_station_1798453380202)
  } else {
    null
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp, vertical = 24.dp)
      .testTag("no_station_found_state"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier
        .widthIn(max = 220.dp)
        .aspectRatio(4f / 3f),
    ) {
      AsyncImage(
        model = R.drawable.img_no_station_1798453380202,
        contentDescription = stringResource(R.string.empty_search_cd),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }

    Spacer(Modifier.height(18.dp))

    Text(
      text = stringResource(R.string.no_station_found_title),
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )

    Spacer(Modifier.height(6.dp))

    Text(
      text = stringResource(R.string.no_station_found_subtitle, query),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )

    Spacer(Modifier.height(18.dp))

    Button(
      onClick = onResetSearch,
      modifier = Modifier.testTag("reset_search_button"),
    ) {
      Text(text = stringResource(R.string.reset_search_action))
    }
  }
}

@Composable
private fun ErrorStationsState(
  message: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = Icons.Outlined.ErrorOutline,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.error,
      modifier = Modifier.size(44.dp),
    )
    Spacer(Modifier.height(12.dp))
    Text(
      text = stringResource(R.string.error_loading_stations),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(16.dp))
    OutlinedButton(onClick = onRetry) {
      Text(stringResource(R.string.retry_action))
    }
  }
}
