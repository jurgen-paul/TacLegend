package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.SymbolRenderType
import com.example.ui.theme.AirspaceClassBBlue
import com.example.ui.theme.AirspaceClassCMagenta
import com.example.ui.theme.AirspaceClassDBlue
import com.example.ui.theme.AirspaceClassEMagenta
import com.example.ui.theme.AirspaceSpecialUseRed
import com.example.ui.theme.AirspaceVfrFlywayGreen
import com.example.ui.theme.NavAidIndigo
import com.example.ui.theme.ObstacleAmber
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalSkyBlue
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TacSymbolCanvas(
  renderType: SymbolRenderType,
  modifier: Modifier = Modifier.size(64.dp),
  tint: Color? = null
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val center = Offset(w / 2f, h / 2f)

      when (renderType) {
        SymbolRenderType.CLASS_B_CIRCLE -> {
          val blueColor = tint ?: AirspaceClassBBlue
          // Outer circle
          drawCircle(color = blueColor, radius = w * 0.42f, style = Stroke(width = 3.5f))
          // Inner core circle
          drawCircle(color = blueColor.copy(alpha = 0.2f), radius = w * 0.22f)
          drawCircle(color = blueColor, radius = w * 0.22f, style = Stroke(width = 2.5f))
          // Fraction line
          drawLine(
            color = blueColor,
            start = Offset(center.x - 12f, center.y),
            end = Offset(center.x + 12f, center.y),
            strokeWidth = 2f
          )
        }

        SymbolRenderType.CLASS_C_CIRCLE -> {
          val magentaColor = tint ?: AirspaceClassCMagenta
          drawCircle(color = magentaColor, radius = w * 0.42f, style = Stroke(width = 3f))
          drawCircle(color = magentaColor.copy(alpha = 0.15f), radius = w * 0.22f)
          drawCircle(color = magentaColor, radius = w * 0.22f, style = Stroke(width = 2.5f))
        }

        SymbolRenderType.CLASS_D_DASHED -> {
          val dBlue = tint ?: AirspaceClassDBlue
          val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
          drawCircle(
            color = dBlue,
            radius = w * 0.4f,
            style = Stroke(width = 3f, pathEffect = dashPathEffect)
          )
          // Boxed number outline in center
          drawRect(
            color = dBlue,
            topLeft = Offset(center.x - 12f, center.y - 8f),
            size = Size(24f, 16f),
            style = Stroke(width = 1.5f)
          )
        }

        SymbolRenderType.CLASS_E_MAGENTA -> {
          val magenta = tint ?: AirspaceClassEMagenta
          drawCircle(color = magenta.copy(alpha = 0.35f), radius = w * 0.42f)
          drawCircle(
            color = magenta,
            radius = w * 0.42f,
            style = Stroke(
              width = 4f,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 4f), 0f)
            )
          )
        }

        SymbolRenderType.PROHIBITED_RESTRICTED, SymbolRenderType.MOA_HAZARD -> {
          val hazardColor = if (renderType == SymbolRenderType.MOA_HAZARD) AirspaceClassCMagenta else AirspaceSpecialUseRed
          val path = Path().apply {
            moveTo(w * 0.15f, h * 0.15f)
            lineTo(w * 0.85f, h * 0.15f)
            lineTo(w * 0.85f, h * 0.85f)
            lineTo(w * 0.15f, h * 0.85f)
            close()
          }
          drawPath(path, color = hazardColor, style = Stroke(width = 2.5f))
          // Draw comb hatch marks
          for (i in 1..4) {
            val offset = w * 0.15f + (i * w * 0.14f)
            drawLine(hazardColor, Offset(offset, h * 0.15f), Offset(offset, h * 0.28f), strokeWidth = 2f)
            drawLine(hazardColor, Offset(offset, h * 0.85f), Offset(offset, h * 0.72f), strokeWidth = 2f)
          }
        }

        SymbolRenderType.VOR_COMPASS_ROSE -> {
          val navColor = tint ?: NavAidIndigo
          // Compass ring
          drawCircle(color = navColor.copy(alpha = 0.6f), radius = w * 0.44f, style = Stroke(width = 1.5f))
          // 12 compass ticks
          for (i in 0 until 12) {
            val angle = Math.toRadians(i * 30.0)
            val outer = Offset(center.x + (w * 0.44f * sin(angle)).toFloat(), center.y - (h * 0.44f * cos(angle)).toFloat())
            val inner = Offset(center.x + (w * 0.36f * sin(angle)).toFloat(), center.y - (h * 0.36f * cos(angle)).toFloat())
            drawLine(color = navColor, start = inner, end = outer, strokeWidth = 1.8f)
          }
          // Center VORTAC hexagon
          val hexPath = Path().apply {
            for (i in 0..5) {
              val angle = Math.toRadians(i * 60.0)
              val x = center.x + (w * 0.15f * sin(angle)).toFloat()
              val y = center.y - (h * 0.15f * cos(angle)).toFloat()
              if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
          }
          drawPath(hexPath, color = navColor, style = Stroke(width = 2.5f))
          drawCircle(color = navColor, radius = 3.5f)
        }

        SymbolRenderType.NDB_SYMBOL -> {
          val ndbColor = tint ?: AirspaceClassCMagenta
          drawCircle(color = ndbColor, radius = w * 0.4f, style = Stroke(width = 1.5f))
          drawCircle(color = ndbColor, radius = w * 0.28f, style = Stroke(width = 1.5f))
          // Concentric dotted field
          for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val dot = Offset(center.x + (w * 0.15f * sin(angle)).toFloat(), center.y - (h * 0.15f * cos(angle)).toFloat())
            drawCircle(color = ndbColor, radius = 2f, center = dot)
          }
        }

        SymbolRenderType.RNAV_WAYPOINT -> {
          val rnavColor = tint ?: AirspaceClassCMagenta
          val starPath = Path().apply {
            moveTo(center.x, center.y - h * 0.4f)
            lineTo(center.x + w * 0.1f, center.y - h * 0.1f)
            lineTo(center.x + w * 0.4f, center.y)
            lineTo(center.x + w * 0.1f, center.y + h * 0.1f)
            lineTo(center.x, center.y + h * 0.4f)
            lineTo(center.x - w * 0.1f, center.y + h * 0.1f)
            lineTo(center.x - w * 0.4f, center.y)
            lineTo(center.x - w * 0.1f, center.y - h * 0.1f)
            close()
          }
          drawPath(starPath, color = rnavColor)
        }

        SymbolRenderType.AIRPORT_HARD_SURFACE -> {
          val aptColor = tint ?: AirspaceClassBBlue
          drawCircle(color = aptColor, radius = w * 0.42f, style = Stroke(width = 2.5f))
          // Cross runway diagram
          drawLine(aptColor, Offset(center.x - w * 0.26f, center.y - h * 0.26f), Offset(center.x + w * 0.26f, center.y + h * 0.26f), strokeWidth = 3f)
          drawLine(aptColor, Offset(center.x - w * 0.22f, center.y + h * 0.18f), Offset(center.x + w * 0.22f, center.y - h * 0.18f), strokeWidth = 2.5f)
        }

        SymbolRenderType.AIRPORT_MILITARY -> {
          val milColor = tint ?: AirspaceClassBBlue
          drawCircle(color = milColor, radius = w * 0.44f, style = Stroke(width = 2f))
          drawCircle(color = milColor, radius = w * 0.36f, style = Stroke(width = 2f))
          drawLine(milColor, Offset(center.x - w * 0.24f, center.y - h * 0.24f), Offset(center.x + w * 0.24f, center.y + h * 0.24f), strokeWidth = 3.5f)
        }

        SymbolRenderType.HELIPORT -> {
          val heliColor = tint ?: AirspaceClassCMagenta
          drawCircle(color = heliColor, radius = w * 0.42f, style = Stroke(width = 2.5f))
          // Bold 'H'
          drawLine(heliColor, Offset(center.x - 10f, center.y - 12f), Offset(center.x - 10f, center.y + 12f), strokeWidth = 3f)
          drawLine(heliColor, Offset(center.x + 10f, center.y - 12f), Offset(center.x + 10f, center.y + 12f), strokeWidth = 3f)
          drawLine(heliColor, Offset(center.x - 10f, center.y), Offset(center.x + 10f, center.y), strokeWidth = 3f)
        }

        SymbolRenderType.OBSTACLE_TOWER_UNLIGHTED -> {
          val obsColor = tint ?: ObstacleAmber
          val towerPath = Path().apply {
            moveTo(center.x, center.y - h * 0.35f)
            lineTo(center.x + w * 0.22f, center.y + h * 0.35f)
            lineTo(center.x - w * 0.22f, center.y + h * 0.35f)
            close()
          }
          drawPath(towerPath, color = obsColor, style = Stroke(width = 2.5f))
          drawCircle(color = obsColor, radius = 3.5f, center = Offset(center.x, center.y - h * 0.35f))
        }

        SymbolRenderType.OBSTACLE_TOWER_LIGHTED -> {
          val obsColor = tint ?: ObstacleAmber
          val towerPath = Path().apply {
            moveTo(center.x, center.y - h * 0.28f)
            lineTo(center.x + w * 0.26f, center.y + h * 0.38f)
            lineTo(center.x - w * 0.26f, center.y + h * 0.38f)
            close()
          }
          drawPath(towerPath, color = obsColor, style = Stroke(width = 3f))
          // Lightning rays at apex
          val flashColor = TacticalAmber
          drawCircle(color = flashColor, radius = 4f, center = Offset(center.x, center.y - h * 0.28f))
          drawLine(flashColor, Offset(center.x, center.y - h * 0.28f), Offset(center.x - 12f, center.y - h * 0.44f), strokeWidth = 2f)
          drawLine(flashColor, Offset(center.x, center.y - h * 0.28f), Offset(center.x + 12f, center.y - h * 0.44f), strokeWidth = 2f)
          drawLine(flashColor, Offset(center.x, center.y - h * 0.28f), Offset(center.x, center.y - h * 0.48f), strokeWidth = 2f)
        }

        SymbolRenderType.WIND_TURBINE_FARM -> {
          val turbineColor = tint ?: ObstacleAmber
          // Three pinwheels
          drawPinwheel(this, Offset(center.x - 12f, center.y + 6f), 10f, turbineColor)
          drawPinwheel(this, Offset(center.x + 12f, center.y + 6f), 10f, turbineColor)
          drawPinwheel(this, Offset(center.x, center.y - 12f), 12f, turbineColor)
        }

        SymbolRenderType.VFR_FLYWAY_ARROW -> {
          val flywayColor = tint ?: AirspaceVfrFlywayGreen
          val arrowPath = Path().apply {
            moveTo(center.x - w * 0.35f, center.y + h * 0.15f)
            lineTo(center.x + w * 0.15f, center.y - h * 0.25f)
            lineTo(center.x + w * 0.15f, center.y - h * 0.4f)
            lineTo(center.x + w * 0.42f, center.y - h * 0.2f)
            lineTo(center.x + w * 0.25f, center.y + h * 0.05f)
            lineTo(center.x + w * 0.25f, center.y - h * 0.08f)
            lineTo(center.x - w * 0.25f, center.y + h * 0.32f)
            close()
          }
          drawPath(arrowPath, color = flywayColor)
        }

        SymbolRenderType.VFR_CHECKPOINT_FLAG -> {
          val flagColor = tint ?: AirspaceClassCMagenta
          // Flagpole
          drawLine(flagColor, Offset(center.x - 10f, center.y + h * 0.35f), Offset(center.x - 10f, center.y - h * 0.35f), strokeWidth = 3f)
          // Pennant
          val flagPath = Path().apply {
            moveTo(center.x - 10f, center.y - h * 0.35f)
            lineTo(center.x + 18f, center.y - h * 0.15f)
            lineTo(center.x - 10f, center.y + 5f)
            close()
          }
          drawPath(flagPath, color = flagColor)
        }

        SymbolRenderType.MEF_NUMBER -> {
          val mefColor = tint ?: TacticalSkyBlue
          drawCircle(color = mefColor.copy(alpha = 0.2f), radius = w * 0.42f)
          // Draw bold representation lines for large 4 and small 6
          drawLine(mefColor, Offset(center.x - 14f, center.y - 12f), Offset(center.x - 14f, center.y + 12f), strokeWidth = 3.5f)
          drawLine(mefColor, Offset(center.x - 14f, center.y + 4f), Offset(center.x - 2f, center.y + 4f), strokeWidth = 3.5f)
          drawLine(mefColor, Offset(center.x - 2f, center.y - 12f), Offset(center.x - 2f, center.y + 12f), strokeWidth = 3.5f)
          // Superscript 6
          drawCircle(color = mefColor, radius = 5f, center = Offset(center.x + 12f, center.y - 4f), style = Stroke(width = 2.5f))
        }

        else -> {
          drawCircle(color = tint ?: TacticalAmber, radius = w * 0.35f, style = Stroke(width = 2f))
        }
      }
    }
  }
}

private fun drawPinwheel(drawScope: DrawScope, center: Offset, radius: Float, color: Color) {
  drawScope.drawCircle(color = color, radius = 2.5f, center = center)
  for (i in 0..2) {
    val angle = Math.toRadians(i * 120.0)
    val end = Offset(center.x + (radius * sin(angle)).toFloat(), center.y - (radius * cos(angle)).toFloat())
    drawScope.drawLine(color = color, start = center, end = end, strokeWidth = 2f)
  }
}
