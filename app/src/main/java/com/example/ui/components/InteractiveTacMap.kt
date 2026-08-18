package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AirspaceClassBBlue
import com.example.ui.theme.AirspaceClassCMagenta
import com.example.ui.theme.AirspaceSpecialUseRed
import com.example.ui.theme.AirspaceVfrFlywayGreen
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitSurface
import com.example.ui.theme.CockpitSurfaceVariant
import com.example.ui.theme.NavAidIndigo
import com.example.ui.theme.ObstacleAmber
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalHazardRed
import com.example.ui.theme.TacticalRadarGreen
import com.example.ui.theme.TacticalSkyBlue
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class ChartPoi(
  val id: String,
  val name: String,
  val code: String,
  val type: String,
  val xRatio: Float, // relative to center: -1.0 to 1.0
  val yRatio: Float,
  val altitudeInfo: String,
  val frequency: String,
  val notes: String
)

@Composable
fun InteractiveTacMap(
  modifier: Modifier = Modifier,
  onSavePoi: ((ChartPoi) -> Unit)? = null
) {
  var scale by remember { mutableFloatStateOf(1.0f) }
  var offsetX by remember { mutableFloatStateOf(0f) }
  var offsetY by remember { mutableFloatStateOf(0f) }

  var showAirspaceRings by remember { mutableStateOf(true) }
  var showNavAids by remember { mutableStateOf(true) }
  var showObstacles by remember { mutableStateOf(true) }
  var showVfrFlyways by remember { mutableStateOf(true) }

  var selectedPoi by remember { mutableStateOf<ChartPoi?>(null) }

  val textMeasurer = rememberTextMeasurer()

  val chartPois = remember {
    listOf(
      ChartPoi(
        id = "ksea_core",
        name = "Seattle-Tacoma Intl (KSEA)",
        code = "KSEA CT-119.9",
        type = "AIRPORT",
        xRatio = 0.0f,
        yRatio = 0.0f,
        altitudeInfo = "Elev: 433' MSL | Rwy 16L/34R 11,901' Hard",
        frequency = "ATIS 127.6 | TWR 119.9 | GND 121.7",
        notes = "Class B Primary Airport. Continuous rotating beacon White-Green. Mode C & ADS-B Out required inside 30nm Mode C Veil."
      ),
      ChartPoi(
        id = "tier_sfc_100",
        name = "Class B Core Surface Tier",
        code = "SFC / 100",
        type = "AIRSPACE",
        xRatio = 0.08f,
        yRatio = -0.12f,
        altitudeInfo = "Surface to 10,000' MSL (Radius 5 NM)",
        frequency = "Seattle Approach 120.10",
        notes = "Mandatory ATC Clearance ('Cleared into Class Bravo') before entering. 3 SM Visibility, Clear of Clouds."
      ),
      ChartPoi(
        id = "tier_30_100",
        name = "Class B Outer Shelf Tier 2",
        code = "30 / 100",
        type = "AIRSPACE",
        xRatio = 0.28f,
        yRatio = -0.32f,
        altitudeInfo = "3,000' MSL to 10,000' MSL (Radius 10 NM)",
        frequency = "Seattle Approach 120.10",
        notes = "Allows VFR transit beneath shelf below 3,000' MSL without Class B clearance."
      ),
      ChartPoi(
        id = "tier_50_100",
        name = "Class B Outer Shelf Tier 3",
        code = "50 / 100",
        type = "AIRSPACE",
        xRatio = -0.45f,
        yRatio = 0.40f,
        altitudeInfo = "5,000' MSL to 10,000' MSL (Radius 20 NM)",
        frequency = "Seattle Approach 120.10",
        notes = "Heavy jet descent corridor for Runway 16L/16R approaches."
      ),
      ChartPoi(
        id = "vor_sea",
        name = "Seattle VORTAC",
        code = "SEA 116.80 Ch 115",
        type = "VOR",
        xRatio = 0.05f,
        yRatio = 0.05f,
        altitudeInfo = "VHF Omni-Range with TACAN DME",
        frequency = "116.80 MHz | Morse: ... . .-",
        notes = "Primary navigational azimuth station for Puget Sound airways."
      ),
      ChartPoi(
        id = "vor_olm",
        name = "Olympia VORTAC",
        code = "OLM 113.40 Ch 81",
        type = "VOR",
        xRatio = -0.65f,
        yRatio = 0.70f,
        altitudeInfo = "High Altitude VORTAC Radial 342°",
        frequency = "113.40 MHz | Morse: --- .-.. --",
        notes = "South arrival corridor waypoint."
      ),
      ChartPoi(
        id = "kbfi_airport",
        name = "Boeing Field / King County Intl (KBFI)",
        code = "KBFI CT-118.7",
        type = "AIRPORT",
        xRatio = -0.05f,
        yRatio = -0.45f,
        altitudeInfo = "Class D Airspace | Ceiling 2,500' MSL",
        frequency = "ATIS 127.75 | TWR 118.7 | GND 121.9",
        notes = "High flight-test and GA traffic. Sits directly underneath Class B 30/100 shelf."
      ),
      ChartPoi(
        id = "flyway_elliott",
        name = "Elliott Bay VFR Flyway",
        code = "FLYWAY 3500",
        type = "VFR_FLYWAY",
        xRatio = -0.22f,
        yRatio = -0.60f,
        altitudeInfo = "Recommended Altitude: 3,500' MSL",
        frequency = "Seattle Approach Advisories 120.10",
        notes = "Standard North-South visual transition west of Seattle downtown skyline."
      ),
      ChartPoi(
        id = "obs_cougar",
        name = "Cougar Mountain Broadcast Masts",
        code = "OBS-1549 (420)",
        type = "OBSTACLE",
        xRatio = 0.55f,
        yRatio = -0.25f,
        altitudeInfo = "Top MSL: 1,549' | Tower AGL: (420')",
        frequency = "FSS 122.20",
        notes = "Lighted antenna farm with high-intensity white strobes."
      ),
      ChartPoi(
        id = "moa_rainier",
        name = "Rainier Military Operations Area",
        code = "RAINIER MOA",
        type = "MILITARY",
        xRatio = 0.70f,
        yRatio = 0.65f,
        altitudeInfo = "11,000' MSL up to 17,999' MSL",
        frequency = "Seattle Center 124.20",
        notes = "Military tactical intercept practice. VFR flight permitted with extreme caution."
      )
    )
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(CockpitSurface)
      .border(1.dp, CockpitBorder, RoundedCornerShape(16.dp))
  ) {
    // Canvas Layer with Pan/Zoom & Tap interaction
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          detectTransformGestures { _, pan, zoom, _ ->
            scale = (scale * zoom).coerceIn(0.6f, 3.5f)
            offsetX = (offsetX + pan.x).coerceIn(-600f, 600f)
            offsetY = (offsetY + pan.y).coerceIn(-600f, 600f)
          }
        }
        .pointerInput(Unit) {
          detectTapGestures { tapOffset ->
            // Check POI hit test
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f + offsetX, h / 2f + offsetY)
            val baseRadius = (w.coerceAtMost(h) * 0.42f) * scale

            var closest: ChartPoi? = null
            var minDistance = Float.MAX_VALUE

            for (poi in chartPois) {
              val px = center.x + (poi.xRatio * baseRadius)
              val py = center.y + (poi.yRatio * baseRadius)
              val dist = sqrt((tapOffset.x - px) * (tapOffset.x - px) + (tapOffset.y - py) * (tapOffset.y - py))
              if (dist < 48f && dist < minDistance) {
                minDistance = dist
                closest = poi
              }
            }
            selectedPoi = closest
          }
        }
    ) {
      val w = size.width
      val h = size.height
      val center = Offset(w / 2f + offsetX, h / 2f + offsetY)
      val baseRadius = (w.coerceAtMost(h) * 0.42f) * scale

      // Draw Background Radar Graticule / Range Rings (5nm, 10nm, 20nm, 30nm Mode C Veil)
      val graticuleColor = CockpitBorder.copy(alpha = 0.5f)
      drawLine(graticuleColor, Offset(0f, center.y), Offset(w, center.y), strokeWidth = 1f)
      drawLine(graticuleColor, Offset(center.x, 0f), Offset(center.x, h), strokeWidth = 1f)

      // 30 NM Mode C Veil (Solid Magenta outer circle)
      if (showAirspaceRings) {
        val veilRadius = baseRadius * 1.5f
        drawCircle(
          color = AirspaceClassCMagenta.copy(alpha = 0.4f),
          radius = veilRadius,
          center = center,
          style = Stroke(width = 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f))
        )
      }

      // Class B Rings & Shelves
      if (showAirspaceRings) {
        // Tier 3: 20 NM (50/100)
        drawCircle(
          color = AirspaceClassBBlue,
          radius = baseRadius * 1.0f,
          center = center,
          style = Stroke(width = 2.5f)
        )
        // Tier 2: 10 NM (30/100)
        drawCircle(
          color = AirspaceClassBBlue.copy(alpha = 0.12f),
          radius = baseRadius * 0.55f,
          center = center
        )
        drawCircle(
          color = AirspaceClassBBlue,
          radius = baseRadius * 0.55f,
          center = center,
          style = Stroke(width = 3.0f)
        )
        // Tier 1: Surface Core 5 NM (SFC/100)
        drawCircle(
          color = AirspaceClassBBlue.copy(alpha = 0.22f),
          radius = baseRadius * 0.28f,
          center = center
        )
        drawCircle(
          color = AirspaceClassBBlue,
          radius = baseRadius * 0.28f,
          center = center,
          style = Stroke(width = 3.5f)
        )
      }

      // VFR Flyway Corridors
      if (showVfrFlyways) {
        val flywayStart = Offset(center.x - baseRadius * 0.25f, center.y - baseRadius * 0.85f)
        val flywayMid = Offset(center.x - baseRadius * 0.22f, center.y - baseRadius * 0.2f)
        val flywayEnd = Offset(center.x - baseRadius * 0.15f, center.y + baseRadius * 0.85f)
        val flywayPath = Path().apply {
          moveTo(flywayStart.x, flywayStart.y)
          lineTo(flywayMid.x, flywayMid.y)
          lineTo(flywayEnd.x, flywayEnd.y)
        }
        drawPath(
          path = flywayPath,
          color = AirspaceVfrFlywayGreen.copy(alpha = 0.75f),
          style = Stroke(width = 5.0f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 8f), 0f))
        )
      }

      // Military Operations Area (MOA) Box
      val moaCenter = Offset(center.x + baseRadius * 0.70f, center.y + baseRadius * 0.65f)
      val moaSize = baseRadius * 0.45f
      drawRect(
        color = AirspaceClassCMagenta.copy(alpha = 0.12f),
        topLeft = Offset(moaCenter.x - moaSize / 2, moaCenter.y - moaSize / 2),
        size = Size(moaSize, moaSize)
      )
      drawRect(
        color = AirspaceClassCMagenta,
        topLeft = Offset(moaCenter.x - moaSize / 2, moaCenter.y - moaSize / 2),
        size = Size(moaSize, moaSize),
        style = Stroke(width = 2f)
      )

      // VOR Compass Radials (from SEA VOR)
      if (showNavAids) {
        val vorPos = Offset(center.x + 0.05f * baseRadius, center.y + 0.05f * baseRadius)
        drawCircle(
          color = NavAidIndigo.copy(alpha = 0.35f),
          radius = baseRadius * 0.40f,
          center = vorPos,
          style = Stroke(width = 1f)
        )
        // Draw selected radials (090, 180, 270, 360)
        for (i in 0..3) {
          val rad = Math.toRadians(i * 90.0)
          val rEnd = Offset(
            vorPos.x + (baseRadius * 0.40f * sin(rad)).toFloat(),
            vorPos.y - (baseRadius * 0.40f * cos(rad)).toFloat()
          )
          drawLine(
            color = NavAidIndigo.copy(alpha = 0.5f),
            start = vorPos,
            end = rEnd,
            strokeWidth = 1.2f
          )
        }
      }

      // Draw Interactive Points of Interest (POIs)
      for (poi in chartPois) {
        val px = center.x + (poi.xRatio * baseRadius)
        val py = center.y + (poi.yRatio * baseRadius)
        val isSelected = selectedPoi?.id == poi.id

        val markerColor = when (poi.type) {
          "AIRPORT" -> TacticalSkyBlue
          "AIRSPACE" -> AirspaceClassBBlue
          "VOR" -> NavAidIndigo
          "OBSTACLE" -> ObstacleAmber
          "VFR_FLYWAY" -> AirspaceVfrFlywayGreen
          "MILITARY" -> AirspaceSpecialUseRed
          else -> TacticalAmber
        }

        // Highlight ring if selected
        if (isSelected) {
          drawCircle(color = TacticalCyan, radius = 18f, center = Offset(px, py), style = Stroke(width = 2.5f))
          drawCircle(color = TacticalCyan.copy(alpha = 0.25f), radius = 18f, center = Offset(px, py))
        }

        // Draw Marker Symbol
        when (poi.type) {
          "AIRPORT" -> {
            drawCircle(color = markerColor, radius = 9f, center = Offset(px, py), style = Stroke(width = 2.5f))
            drawCircle(color = markerColor, radius = 3.5f, center = Offset(px, py))
            drawLine(markerColor, Offset(px - 14f, py), Offset(px + 14f, py), strokeWidth = 2f)
            drawLine(markerColor, Offset(px, py - 14f), Offset(px, py + 14f), strokeWidth = 2f)
          }

          "VOR" -> {
            val hexPath = Path().apply {
              for (i in 0..5) {
                val angle = Math.toRadians(i * 60.0)
                val hx = px + (8f * sin(angle)).toFloat()
                val hy = py - (8f * cos(angle)).toFloat()
                if (i == 0) moveTo(hx, hy) else lineTo(hx, hy)
              }
              close()
            }
            drawPath(hexPath, color = markerColor, style = Stroke(width = 2f))
            drawCircle(color = markerColor, radius = 2.5f, center = Offset(px, py))
          }

          "OBSTACLE" -> {
            val towerPath = Path().apply {
              moveTo(px, py - 10f)
              lineTo(px + 7f, py + 8f)
              lineTo(px - 7f, py + 8f)
              close()
            }
            drawPath(towerPath, color = markerColor, style = Stroke(width = 2f))
            drawCircle(color = TacticalAmber, radius = 3f, center = Offset(px, py - 10f))
          }

          else -> {
            drawCircle(color = markerColor, radius = 6f, center = Offset(px, py))
          }
        }

        // Draw Code Label
        val textLayout = textMeasurer.measure(
          text = poi.code,
          style = TextStyle(
            color = if (isSelected) TacticalCyan else Color.White.copy(alpha = 0.85f),
            fontSize = (10f * scale.coerceIn(0.85f, 1.25f)).sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold
          )
        )
        drawText(
          textLayoutResult = textLayout,
          topLeft = Offset(px + 10f, py - 6f)
        )
      }
    }

    // Top Layer Filter Controls & Zoom buttons
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = CockpitSurfaceVariant.copy(alpha = 0.9f)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Navigation,
                contentDescription = "TAC Seattle",
                tint = TacticalAmber,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "SEATTLE TAC 1:250,000",
                style = MaterialTheme.typography.labelSmall,
                color = TacticalAmber
              )
            }
          }

          Text(
            text = "Zoom: ${(scale * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        // Zoom & Reset Action Buttons
        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = { scale = (scale + 0.3f).coerceAtMost(3.5f) },
            modifier = Modifier
              .size(32.dp)
              .background(CockpitSurfaceVariant, CircleShape)
              .testTag("zoom_in_button")
          ) {
            Icon(Icons.Default.Add, contentDescription = "Zoom In", tint = Color.White, modifier = Modifier.size(16.dp))
          }

          IconButton(
            onClick = { scale = (scale - 0.3f).coerceAtLeast(0.6f) },
            modifier = Modifier
              .size(32.dp)
              .background(CockpitSurfaceVariant, CircleShape)
              .testTag("zoom_out_button")
          ) {
            Icon(Icons.Default.Remove, contentDescription = "Zoom Out", tint = Color.White, modifier = Modifier.size(16.dp))
          }

          IconButton(
            onClick = {
              scale = 1.0f
              offsetX = 0f
              offsetY = 0f
            },
            modifier = Modifier
              .size(32.dp)
              .background(CockpitSurfaceVariant, CircleShape)
              .testTag("reset_map_button")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset View", tint = TacticalCyan, modifier = Modifier.size(16.dp))
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Layer Filter Chips
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        FilterChip(
          selected = showAirspaceRings,
          onClick = { showAirspaceRings = !showAirspaceRings },
          label = { Text("Class B/C", fontSize = 11.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AirspaceClassBBlue.copy(alpha = 0.3f),
            selectedLabelColor = Color.White
          ),
          modifier = Modifier.height(28.dp)
        )
        FilterChip(
          selected = showNavAids,
          onClick = { showNavAids = !showNavAids },
          label = { Text("VOR/Nav", fontSize = 11.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NavAidIndigo.copy(alpha = 0.3f),
            selectedLabelColor = Color.White
          ),
          modifier = Modifier.height(28.dp)
        )
        FilterChip(
          selected = showVfrFlyways,
          onClick = { showVfrFlyways = !showVfrFlyways },
          label = { Text("Flyways", fontSize = 11.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AirspaceVfrFlywayGreen.copy(alpha = 0.3f),
            selectedLabelColor = Color.White
          ),
          modifier = Modifier.height(28.dp)
        )
      }
    }

    // Bottom Selected POI Inspector Card
    AnimatedVisibility(
      visible = selectedPoi != null,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(12.dp)
    ) {
      selectedPoi?.let { poi ->
        Card(
          colors = CardDefaults.cardColors(containerColor = CockpitSurfaceVariant),
          shape = RoundedCornerShape(12.dp),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(TacticalAmber)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("poi_detail_card")
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = poi.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = poi.code,
                  style = MaterialTheme.typography.labelSmall,
                  color = TacticalCyan
                )
              }

              Row {
                if (onSavePoi != null) {
                  IconButton(
                    onClick = { onSavePoi(poi) },
                    modifier = Modifier.size(32.dp).testTag("save_poi_button")
                  ) {
                    Icon(Icons.Default.BookmarkBorder, contentDescription = "Save Waypoint", tint = TacticalAmber)
                  }
                }
                IconButton(
                  onClick = { selectedPoi = null },
                  modifier = Modifier.size(32.dp)
                ) {
                  Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.7f))
                }
              }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
              shape = RoundedCornerShape(6.dp),
              color = CockpitSurface.copy(alpha = 0.6f),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(8.dp)) {
                Text(
                  text = poi.altitudeInfo,
                  style = MaterialTheme.typography.bodySmall,
                  color = TacticalAmber
                )
                Text(
                  text = "COMMS: ${poi.frequency}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = poi.notes,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }
    }
  }
}
