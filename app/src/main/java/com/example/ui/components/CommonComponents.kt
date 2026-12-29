package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.PyLineTheme

@Composable
fun TeachingSimulationPill(
  modifier: Modifier = Modifier,
) {
  val semantic = PyLineTheme.semanticColors
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(semantic.sampleBadgeBg)
      .border(1.dp, semantic.lineGold.copy(alpha = 0.4f), RoundedCornerShape(50))
      .padding(horizontal = 10.dp, vertical = 4.dp)
      .semantics(mergeDescendants = true) {},
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Icon(
      imageVector = Icons.Outlined.School,
      contentDescription = null,
      tint = semantic.sampleBadgeFg,
      modifier = Modifier.size(13.dp),
    )
    Text(
      text = stringResource(R.string.teaching_simulation_badge),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = semantic.sampleBadgeFg,
      maxLines = 1,
    )
  }
}

@Composable
fun SampleDataBanner(
  text: String,
  modifier: Modifier = Modifier,
) {
  val semantic = PyLineTheme.semanticColors
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = semantic.sampleBadgeBg,
    border = androidx.compose.foundation.BorderStroke(
      width = 1.dp,
      color = semantic.lineGold.copy(alpha = 0.4f),
    ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.Info,
        contentDescription = null,
        tint = semantic.sampleBadgeFg,
        modifier = Modifier
          .padding(top = 1.dp)
          .size(18.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = semantic.sampleBadgeFg,
      )
    }
  }
}

@Composable
fun StationCodeChip(
  code: String,
  isTerminus: Boolean,
  modifier: Modifier = Modifier,
) {
  val semantic = PyLineTheme.semanticColors
  val bg = if (isTerminus) MaterialTheme.colorScheme.primary else semantic.lineGold.copy(alpha = 0.16f)
  val fg = if (isTerminus) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
  val borderColor = if (isTerminus) MaterialTheme.colorScheme.primary else semantic.lineGold.copy(alpha = 0.55f)

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(bg)
      .border(1.dp, borderColor, RoundedCornerShape(8.dp))
      .padding(horizontal = 8.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = code,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
      color = fg,
      maxLines = 1,
    )
  }
}

@Composable
fun SampleTagBadge(
  label: String = stringResource(R.string.detail_sample_badge),
  modifier: Modifier = Modifier,
) {
  val semantic = PyLineTheme.semanticColors
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(6.dp))
      .background(semantic.sampleBadgeBg)
      .padding(horizontal = 7.dp, vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(6.dp)
        .clip(CircleShape)
        .background(semantic.lineGold)
    )
    Spacer(Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = semantic.sampleBadgeFg,
      maxLines = 1,
    )
  }
}

@Composable
fun SectionEyebrow(
  text: String,
  accentColor: Color = PyLineTheme.semanticColors.lineGold,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier = Modifier
        .size(width = 14.dp, height = 3.dp)
        .clip(RoundedCornerShape(2.dp))
        .background(accentColor)
    )
    Text(
      text = text.uppercase(),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
  }
}
