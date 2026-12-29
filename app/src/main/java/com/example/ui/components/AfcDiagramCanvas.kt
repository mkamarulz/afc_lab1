package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Contactless
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SensorDoor
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.model.AfcDataFlow
import com.example.data.model.AfcNode
import com.example.data.model.AfcNodeId
import com.example.ui.theme.PyLineTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class FlowCurve(
  val start: Offset,
  val control: Offset,
  val end: Offset,
)

private fun quadraticPoint(curve: FlowCurve, t: Float): Offset {
  val u = 1f - t
  val x = u * u * curve.start.x + 2f * u * t * curve.control.x + t * t * curve.end.x
  val y = u * u * curve.start.y + 2f * u * t * curve.control.y + t * t * curve.end.y
  return Offset(x, y)
}

private fun quadraticTangent(curve: FlowCurve, t: Float): Offset {
  val dx = 2f * (1f - t) * (curve.control.x - curve.start.x) + 2f * t * (curve.end.x - curve.control.x)
  val dy = 2f * (1f - t) * (curve.control.y - curve.start.y) + 2f * t * (curve.end.y - curve.control.y)
  return Offset(dx, dy)
}

private fun nodeIcon(id: AfcNodeId): ImageVector = when (id) {
  AfcNodeId.FARE_MEDIA -> Icons.Outlined.Contactless
  AfcNodeId.FARE_GATE -> Icons.Outlined.SensorDoor
  AfcNodeId.TVM -> Icons.Outlined.ConfirmationNumber
  AfcNodeId.STATION_COMPUTER -> Icons.Outlined.Dns
  AfcNodeId.CENTRAL_SYSTEM -> Icons.Outlined.CloudSync
}

@Composable
fun AfcInteractiveDiagram(
  nodes: List<AfcNode>,
  allFlows: List<AfcDataFlow>,
  activeFlows: List<AfcDataFlow>,
  selectedNodeId: AfcNodeId,
  animatePackets: Boolean,
  onSelectNode: (AfcNodeId) -> Unit,
  onToggleAnimation: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = PyLineTheme.semanticColors
  val transition = rememberInfiniteTransition(label = "afc_packet_flow")
  val packetProgress by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "packet_t",
  )

  val activeIds = activeFlows.map { it.id }.toSet()
  val nodeColorMap = AfcNodeId.entries.associateWith { semantic.nodeColor(it) }
  val inactiveLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
  val gridColor = semantic.diagramGrid
  val canvasBg = semantic.diagramCanvasBg

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = canvasBg,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column {
      // Diagram toolbar row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "AFC SCHEMATIC · 4 LAYERS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Tap a component to inspect its connections",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
          )
        }
        IconButton(
          onClick = onToggleAnimation,
          modifier = Modifier.testTag("diagram_toggle_animation_button"),
        ) {
          Icon(
            imageVector = if (animatePackets) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
            contentDescription = if (animatePackets) "Pause flow animation" else "Play flow animation",
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      // Interactive schematic stage
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .height(412.dp)
          .padding(horizontal = 8.dp),
      ) {
        val density = LocalDensity.current
        val stageW = constraints.maxWidth.toFloat()
        val stageH = constraints.maxHeight.toFloat()

        // Node centers as normalized coordinates (x, y)
        val centers = mapOf(
          AfcNodeId.FARE_MEDIA to Offset(stageW * 0.50f, stageH * 0.13f),
          AfcNodeId.FARE_GATE to Offset(stageW * 0.24f, stageH * 0.40f),
          AfcNodeId.TVM to Offset(stageW * 0.76f, stageH * 0.40f),
          AfcNodeId.STATION_COMPUTER to Offset(stageW * 0.50f, stageH * 0.66f),
          AfcNodeId.CENTRAL_SYSTEM to Offset(stageW * 0.50f, stageH * 0.89f),
        )

        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)

        Canvas(modifier = Modifier.fillMaxSize()) {
          // Blueprint subtle grid
          val step = 28.dp.toPx()
          var x = step
          while (x < size.width) {
            drawLine(gridColor.copy(alpha = 0.55f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
          }
          var y = step
          while (y < size.height) {
            drawLine(gridColor.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
          }

          // Subtle horizontal layer bands labels line dividers
          listOf(0.265f, 0.53f, 0.775f).forEach { frac ->
            val ly = size.height * frac
            drawLine(
              color = gridColor,
              start = Offset(12.dp.toPx(), ly),
              end = Offset(size.width - 12.dp.toPx(), ly),
              strokeWidth = 1.5f,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f),
            )
          }

          // Draw every flow curve with offset so bidirectional lanes never collide
          allFlows.forEach { flow ->
            val from = centers.getValue(flow.fromNode)
            val to = centers.getValue(flow.toNode)
            val isActive = flow.id in activeIds
            val isConnectedToSelected = flow.fromNode == selectedNodeId || flow.toNode == selectedNodeId

            val mid = Offset((from.x + to.x) / 2f, (from.y + to.y) / 2f)
            val dir = Offset(to.x - from.x, to.y - from.y)
            val len = kotlin.math.hypot(dir.x, dir.y).coerceAtLeast(1f)
            val normal = Offset(-dir.y / len, dir.x / len)

            val laneOffset = when (flow.id) {
              "fm_to_ag" -> -20.dp.toPx()
              "ag_to_fm" -> 18.dp.toPx()
              "fm_to_tvm" -> 20.dp.toPx()
              "tvm_to_fm" -> -18.dp.toPx()
              "ag_to_sc" -> 18.dp.toPx()
              "sc_to_edge" -> -22.dp.toPx()
              "tvm_to_sc" -> -18.dp.toPx()
              "sc_to_tvm_policy" -> 22.dp.toPx()
              "sc_to_cs" -> -24.dp.toPx()
              "cs_to_sc" -> 24.dp.toPx()
              else -> 0f
            }

            val curve = FlowCurve(
              start = from,
              control = Offset(mid.x + normal.x * laneOffset, mid.y + normal.y * laneOffset),
              end = to,
            )

            val path = Path().apply {
              moveTo(curve.start.x, curve.start.y)
              quadraticTo(curve.control.x, curve.control.y, curve.end.x, curve.end.y)
            }

            val baseColor = nodeColorMap[flow.fromNode] ?: Color.Gray
            val strokeColor = when {
              isActive && isConnectedToSelected -> baseColor
              isActive -> baseColor.copy(alpha = 0.52f)
              else -> inactiveLineColor.copy(alpha = 0.25f)
            }
            val strokeWidth = when {
              isActive && isConnectedToSelected -> 3.2.dp.toPx()
              isActive -> 2.dp.toPx()
              else -> 1.2.dp.toPx()
            }

            drawPath(
              path = path,
              color = strokeColor,
              style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                pathEffect = if (flow.isPolicyFeed) dashEffect else null,
              ),
            )

            if (isActive) {
              // Midpoint directional chevron so learners can read direction even when paused
              val midPt = quadraticPoint(curve, 0.5f)
              val tan = quadraticTangent(curve, 0.5f)
              val angle = atan2(tan.y, tan.x)
              val arrowSize = if (isConnectedToSelected) 7.dp.toPx() else 5.dp.toPx()
              val leftWing = Offset(
                midPt.x - arrowSize * cos(angle - PI / 5.5).toFloat(),
                midPt.y - arrowSize * sin(angle - PI / 5.5).toFloat(),
              )
              val rightWing = Offset(
                midPt.x - arrowSize * cos(angle + PI / 5.5).toFloat(),
                midPt.y - arrowSize * sin(angle + PI / 5.5).toFloat(),
              )
              drawLine(strokeColor, leftWing, midPt, strokeWidth = strokeWidth, cap = StrokeCap.Round)
              drawLine(strokeColor, rightWing, midPt, strokeWidth = strokeWidth, cap = StrokeCap.Round)

              // Traveling packet dot along active curves
              if (animatePackets) {
                val phaseOffset = (flow.id.hashCode().and(0xFF)) / 255f
                val t = (packetProgress + phaseOffset) % 1f
                // Keep packets slightly inside visible area between node boundaries
                val clampedT = 0.14f + t * 0.72f
                val pt = quadraticPoint(curve, clampedT)
                val radius = if (isConnectedToSelected) 5.dp.toPx() else 3.5.dp.toPx()
                drawCircle(
                  color = baseColor.copy(alpha = 0.28f),
                  radius = radius * 1.9f,
                  center = pt,
                )
                drawCircle(
                  color = baseColor,
                  radius = radius,
                  center = pt,
                )
                drawCircle(
                  color = Color.White.copy(alpha = 0.85f),
                  radius = radius * 0.42f,
                  center = pt,
                )
              }
            }
          }
        }

        // Layer micro labels in left margin
        DiagramLayerTag("L1", Modifier.align(Alignment.TopStart).padding(top = 6.dp, start = 4.dp))
        DiagramLayerTag("L2", Modifier.align(Alignment.TopStart).padding(top = 114.dp, start = 4.dp))
        DiagramLayerTag("L3", Modifier.align(Alignment.TopStart).padding(top = 224.dp, start = 4.dp))
        DiagramLayerTag("L4", Modifier.align(Alignment.TopStart).padding(top = 324.dp, start = 4.dp))

        // Interactive node tiles positioned over their schematic centers
        val narrowWidth = with(density) { (stageW * 0.42f).toDp().coerceIn(132.dp, 168.dp) }
        val wideWidth = with(density) { (stageW * 0.58f).toDp().coerceIn(176.dp, 240.dp) }
        val nodeHeight = 62.dp

        nodes.forEach { node ->
          val center = centers.getValue(node.id)
          val tileWidth: Dp = if (node.id == AfcNodeId.FARE_GATE || node.id == AfcNodeId.TVM) {
            narrowWidth
          } else {
            wideWidth
          }
          val xPx = (center.x - with(density) { tileWidth.toPx() } / 2f).roundToInt()
          val yPx = (center.y - with(density) { nodeHeight.toPx() } / 2f).roundToInt()

          DiagramNodeTile(
            node = node,
            accentColor = semantic.nodeColor(node.id),
            isSelected = node.id == selectedNodeId,
            onClick = { onSelectNode(node.id) },
            modifier = Modifier
              .offset { IntOffset(xPx, yPx) }
              .width(tileWidth)
              .height(nodeHeight),
          )
        }
      }

      // Diagram legend
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FlowLegendItem(
          label = "Transaction Flow",
          dashed = false,
          color = semantic.fareGate,
        )
        FlowLegendItem(
          label = "Policy / Sync Feed",
          dashed = true,
          color = semantic.stationComputer,
        )
      }
    }
  }
}

@Composable
private fun DiagramLayerTag(
  text: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(4.dp))
      .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
      .padding(horizontal = 5.dp, vertical = 2.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun FlowLegendItem(
  label: String,
  dashed: Boolean,
  color: Color,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Canvas(modifier = Modifier.size(width = 22.dp, height = 6.dp)) {
      drawLine(
        color = color,
        start = Offset(0f, size.height / 2f),
        end = Offset(size.width, size.height / 2f),
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round,
        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f) else null,
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun DiagramNodeTile(
  node: AfcNode,
  accentColor: Color,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val containerColor = if (isSelected) {
    MaterialTheme.colorScheme.surface
  } else {
    MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
  }
  val borderColor = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant
  val borderWidth = if (isSelected) 2.2.dp else 1.dp

  Surface(
    modifier = modifier
      .testTag("afc_node_${node.shortCode.lowercase()}")
      .semantics {
        selected = isSelected
        contentDescription = "${node.title}, ${node.subtitle}. Tap to inspect."
      }
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = BorderStroke(borderWidth, borderColor),
    shadowElevation = if (isSelected) 6.dp else 2.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(accentColor.copy(alpha = if (isSelected) 0.22f else 0.13f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = nodeIcon(node.id),
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(19.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = node.shortCode,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = accentColor,
          maxLines = 1,
        )
        Text(
          text = node.title.replace("Automatic ", "").replace("Ticket Vending Machine", "TVM Kiosk"),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = node.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Start,
        )
      }
    }
  }
}
