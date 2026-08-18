package com.example.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AviationCatalog
import com.example.model.FlightCalculations
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitSurface
import com.example.ui.theme.CockpitSurfaceVariant
import com.example.ui.theme.DeepAeroNavy
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalRadarGreen
import com.example.ui.theme.TacticalSkyBlue

@Composable
fun TacticalCalculatorScreen(
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0: E6B Enroute Leg, 1: Density Altitude, 2: Airspace Rules Matrix

  // E6B Inputs
  var tasInput by remember { mutableStateOf("140") }
  var courseInput by remember { mutableStateOf("180") }
  var windDirInput by remember { mutableStateOf("220") }
  var windSpeedInput by remember { mutableStateOf("15") }
  var magVarInput by remember { mutableStateOf("15") } // 15° East = -15, West = +15
  var distInput by remember { mutableStateOf("65") }
  var fuelFlowInput by remember { mutableStateOf("11.5") }

  // Density Altitude Inputs
  var elevInput by remember { mutableStateOf("433") }
  var altimInput by remember { mutableStateOf("29.92") }
  var tempInput by remember { mutableStateOf("24") }

  val legResult = remember(tasInput, courseInput, windDirInput, windSpeedInput, magVarInput, distInput, fuelFlowInput) {
    val tas = tasInput.toDoubleOrNull() ?: 120.0
    val course = courseInput.toDoubleOrNull() ?: 0.0
    val windDir = windDirInput.toDoubleOrNull() ?: 0.0
    val windSpeed = windSpeedInput.toDoubleOrNull() ?: 0.0
    val magVar = magVarInput.toDoubleOrNull() ?: 0.0
    val dist = distInput.toDoubleOrNull() ?: 50.0
    val gph = fuelFlowInput.toDoubleOrNull() ?: 10.0
    FlightCalculations.computeFlightLeg(tas, course, windDir, windSpeed, magVar, dist, gph)
  }

  val densityResult = remember(elevInput, altimInput, tempInput) {
    val elev = elevInput.toDoubleOrNull() ?: 0.0
    val altim = altimInput.toDoubleOrNull() ?: 29.92
    val temp = tempInput.toDoubleOrNull() ?: 15.0
    FlightCalculations.computeDensityAltitude(elev, altim, temp)
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(DeepAeroNavy)
  ) {
    // Header & Tab Bar
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(CockpitSurface)
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "E6B FLIGHT CALCULATOR",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "Tactical Navigation, Wind Vectors & Performance",
            style = MaterialTheme.typography.labelSmall,
            color = TacticalAmber
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = CockpitSurfaceVariant,
        contentColor = TacticalAmber,
        indicator = { tabPositions ->
          TabRowDefaults.SecondaryIndicator(
            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
            color = TacticalAmber,
            height = 3.dp
          )
        },
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("E6B ENROUTE", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
          modifier = Modifier.testTag("tab_calc_e6b")
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("DENSITY ALT", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
          modifier = Modifier.testTag("tab_calc_density")
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("AIRSPACE VFR", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
          modifier = Modifier.testTag("tab_calc_airspace")
        )
      }
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      when (selectedTab) {
        0 -> {
          // E6B Enroute Leg Calculator
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CockpitSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "FLIGHT PARAMETERS",
                style = MaterialTheme.typography.labelSmall,
                color = TacticalAmber
              )

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = tasInput,
                  onValueChange = { tasInput = it },
                  label = { Text("TAS (kts)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TacticalAmber,
                    unfocusedBorderColor = CockpitBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                  ),
                  modifier = Modifier.weight(1f).testTag("input_tas")
                )

                OutlinedTextField(
                  value = courseInput,
                  onValueChange = { courseInput = it },
                  label = { Text("True Course (°)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TacticalAmber,
                    unfocusedBorderColor = CockpitBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                  ),
                  modifier = Modifier.weight(1f).testTag("input_course")
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = windDirInput,
                  onValueChange = { windDirInput = it },
                  label = { Text("Wind Dir (°)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TacticalAmber,
                    unfocusedBorderColor = CockpitBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                  ),
                  modifier = Modifier.weight(1f).testTag("input_wind_dir")
                )

                OutlinedTextField(
                  value = windSpeedInput,
                  onValueChange = { windSpeedInput = it },
                  label = { Text("Wind Spd (kts)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TacticalAmber,
                    unfocusedBorderColor = CockpitBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                  ),
                  modifier = Modifier.weight(1f).testTag("input_wind_spd")
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = distInput,
                  onValueChange = { distInput = it },
                  label = { Text("Dist (NM)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TacticalAmber,
                    unfocusedBorderColor = CockpitBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                  ),
                  modifier = Modifier.weight(1f).testTag("input_distance")
                )

                OutlinedTextField(
                  value = fuelFlowInput,
                  onValueChange = { fuelFlowInput = it },
                  label = { Text("Fuel Burn (GPH)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TacticalAmber,
                    unfocusedBorderColor = CockpitBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                  ),
                  modifier = Modifier.weight(1f).testTag("input_fuel_flow")
                )
              }
            }
          }

          // Output Telemetry Matrix
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CockpitSurfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, TacticalAmber),
            modifier = Modifier.fillMaxWidth().testTag("e6b_results_card")
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "TACTICAL VECTOR COMPUTATION",
                style = MaterialTheme.typography.labelSmall,
                color = TacticalAmber,
                fontWeight = FontWeight.Bold
              )

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                ResultMetricItem("MAGNETIC HDG", "${legResult.magneticHeadingDeg.toInt()}°", TacticalAmber)
                ResultMetricItem("GROUND SPEED", "${legResult.groundSpeedKts.toInt()} kts", TacticalCyan)
                ResultMetricItem("WIND CORRECTION", "${if (legResult.windCorrectionAngleDeg >= 0) "+" else ""}${legResult.windCorrectionAngleDeg}°", TacticalSkyBlue)
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                ResultMetricItem("ENROUTE TIME", "${legResult.estimatedTimeEnrouteMin} min", TacticalRadarGreen)
                ResultMetricItem("EST. FUEL BURN", "${legResult.totalFuelBurnGal} gal", TacticalAmber)
                ResultMetricItem("CROSSWIND", "${legResult.crosswindKts} kts", Color.White)
              }
            }
          }
        }

        1 -> {
          // Density Altitude Calculator
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CockpitSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "AIRPORT METEOROLOGY",
                style = MaterialTheme.typography.labelSmall,
                color = TacticalAmber
              )

              Spacer(modifier = Modifier.height(12.dp))

              OutlinedTextField(
                value = elevInput,
                onValueChange = { elevInput = it },
                label = { Text("Airport Elevation (ft MSL)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = TacticalAmber,
                  unfocusedBorderColor = CockpitBorder,
                  focusedTextColor = Color.White,
                  unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().testTag("input_elevation")
              )

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = altimInput,
                  onValueChange = { altimInput = it },
                  label = { Text("Altimeter (inHg)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TacticalAmber,
                    unfocusedBorderColor = CockpitBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                  ),
                  modifier = Modifier.weight(1f).testTag("input_altimeter")
                )

                OutlinedTextField(
                  value = tempInput,
                  onValueChange = { tempInput = it },
                  label = { Text("OAT Temp (°C)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TacticalAmber,
                    unfocusedBorderColor = CockpitBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                  ),
                  modifier = Modifier.weight(1f).testTag("input_temp")
                )
              }
            }
          }

          // Density Alt Output
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CockpitSurfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, TacticalSkyBlue),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "PERFORMANCE ALTITUDES",
                style = MaterialTheme.typography.labelSmall,
                color = TacticalSkyBlue,
                fontWeight = FontWeight.Bold
              )

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                ResultMetricItem("DENSITY ALTITUDE", "${densityResult.densityAltitudeFt} ft", TacticalAmber)
                ResultMetricItem("PRESSURE ALTITUDE", "${densityResult.pressureAltitudeFt} ft", TacticalCyan)
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                ResultMetricItem("ISA STANDARD TEMP", "${densityResult.isaStandardTempC}°C", Color.White)
                ResultMetricItem("ISA DEVIATION", "${if (densityResult.isaDeviationC >= 0) "+" else ""}${densityResult.isaDeviationC}°C", TacticalSkyBlue)
              }
            }
          }
        }

        2 -> {
          // Airspace VFR Matrix
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AviationCatalog.AIRSPACE_RULES.forEach { rule ->
              Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = CockpitSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = rule.airspaceClass,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = TacticalAmber
                    )
                    Surface(
                      shape = RoundedCornerShape(4.dp),
                      color = TacticalCyan.copy(alpha = 0.2f)
                    ) {
                      Text(
                        text = "VFR: ${rule.vfrVisibility}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TacticalCyan,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(6.dp))

                  Text(
                    text = "Dimensions: ${rule.dimensions}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                  )

                  Text(
                    text = "Cloud Clearance: ${rule.cloudClearance}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TacticalSkyBlue
                  )

                  Text(
                    text = "Entry: ${rule.entryRequirements}",
                    style = MaterialTheme.typography.labelSmall,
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
}

@Composable
private fun ResultMetricItem(
  label: String,
  value: String,
  color: Color
) {
  Column {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontSize = 9.sp
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Monospace,
      color = color
    )
  }
}
