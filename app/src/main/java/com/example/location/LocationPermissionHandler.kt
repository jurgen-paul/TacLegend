package com.example.location

import android.Manifest
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsNotFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitSurface
import com.example.ui.theme.CockpitSurfaceVariant
import com.example.ui.theme.DeepAeroNavy
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalRadarGreen
import com.example.ui.theme.TacticalSkyBlue
import com.example.ui.theme.TacticalWarningOrange

@Composable
fun CockpitGpsCoordinateCard(
  locationManager: TacLocationManager,
  modifier: Modifier = Modifier
) {
  val locationState by locationManager.locationState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  // Permission Launcher
  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
    val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
    if (fineGranted || coarseGranted) {
      locationManager.requestCurrentLocation()
      locationManager.startLocationUpdates()
    }
  }

  LaunchedEffect(Unit) {
    if (locationManager.hasLocationPermission()) {
      locationManager.requestCurrentLocation()
      locationManager.startLocationUpdates()
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      locationManager.stopLocationUpdates()
    }
  }

  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = CockpitSurface),
    border = BorderStroke(1.dp, TacticalCyan.copy(alpha = 0.5f)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("cockpit_gps_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Header: GPS Lock Status & Quick Action
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(TacticalCyan.copy(alpha = 0.15f))
              .border(1.dp, TacticalCyan, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (locationState is TacLocationState.Available) Icons.Default.GpsFixed else Icons.Default.GpsNotFixed,
              contentDescription = "GPS Status",
              tint = if (locationState is TacLocationState.Available) TacticalRadarGreen else TacticalAmber,
              modifier = Modifier.size(16.dp)
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          Column {
            Text(
              text = "TACTICAL GPS TELEMETRY",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Black,
              color = TacticalCyan,
              letterSpacing = 1.sp
            )
            Text(
              text = when (locationState) {
                is TacLocationState.Available -> "SATELLITE FIX ACQUIRED"
                is TacLocationState.Requesting -> "ACQUIRING SATELLITE FIX..."
                is TacLocationState.PermissionDenied -> "LOCATION ACCESS REQUIRED"
                else -> "GPS STANDBY"
              },
              style = MaterialTheme.typography.labelSmall,
              color = when (locationState) {
                is TacLocationState.Available -> TacticalRadarGreen
                is TacLocationState.Requesting -> TacticalAmber
                else -> Color.White.copy(alpha = 0.6f)
              }
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (locationState is TacLocationState.Requesting) {
            CircularProgressIndicator(
              color = TacticalCyan,
              modifier = Modifier.size(20.dp),
              strokeWidth = 2.dp
            )
          } else {
            IconButton(
              onClick = {
                if (locationManager.hasLocationPermission()) {
                  locationManager.requestCurrentLocation()
                } else {
                  permissionLauncher.launch(
                    arrayOf(
                      Manifest.permission.ACCESS_FINE_LOCATION,
                      Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                  )
                }
              },
              modifier = Modifier.testTag("refresh_gps_button")
            ) {
              Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Sync GPS",
                tint = TacticalCyan,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }

      when (val state = locationState) {
        is TacLocationState.Available -> {
          // Primary DMS Coordinates Banner
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = CockpitSurfaceVariant,
            border = BorderStroke(1.dp, CockpitBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "COCKPIT POSITION (DMS)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = state.formattedDms,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = TacticalCyan
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "DECIMAL: ${state.formattedDecimal} (±${"%.1f".format(state.accuracyMeters)}m)",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.7f)
              )
            }
          }

          // Telemetry Row: Altitude, Speed, Distance to Base
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = CockpitSurfaceVariant,
              modifier = Modifier.weight(1f)
            ) {
              Column(modifier = Modifier.padding(8.dp)) {
                Text("GPS ALTITUDE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                Text("${state.altitudeFt} FT MSL", fontWeight = FontWeight.Bold, color = TacticalAmber, fontSize = 13.sp)
              }
            }

            Surface(
              shape = RoundedCornerShape(8.dp),
              color = CockpitSurfaceVariant,
              modifier = Modifier.weight(1f)
            ) {
              Column(modifier = Modifier.padding(8.dp)) {
                Text("GROUND SPEED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                Text("${state.speedKts} KTS", fontWeight = FontWeight.Bold, color = TacticalRadarGreen, fontSize = 13.sp)
              }
            }

            Surface(
              shape = RoundedCornerShape(8.dp),
              color = CockpitSurfaceVariant,
              modifier = Modifier.weight(1.1f)
            ) {
              Column(modifier = Modifier.padding(8.dp)) {
                Text("DIST TO SEA-TAC", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                Text("${state.distanceFromBaseNm} NM", fontWeight = FontWeight.Bold, color = TacticalSkyBlue, fontSize = 13.sp)
              }
            }
          }

          // Nearest Airspace Clearance Fix
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = TacticalSkyBlue.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, TacticalSkyBlue.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(Icons.Default.NearMe, contentDescription = null, tint = TacticalSkyBlue, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "NEAREST AIRSPACE: ${state.nearestAirspaceFix}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = TacticalSkyBlue
              )
            }
          }
        }

        is TacLocationState.PermissionDenied -> {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "Enable Location permission to view real-time aeronautical position, Ground Speed, and proximity to Class B boundaries.",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.8f),
              modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Button(
                onClick = {
                  permissionLauncher.launch(
                    arrayOf(
                      Manifest.permission.ACCESS_FINE_LOCATION,
                      Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                  )
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = TacticalCyan,
                  contentColor = DeepAeroNavy
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).testTag("grant_location_permission_button")
              ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("GRANT GPS ACCESS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
              }

              OutlinedButton(
                onClick = {
                  // Simulate Seattle TAC center coordinates
                  locationManager.setSimulatedLocation(47.4502, -122.3088, 2500)
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TacticalAmber),
                border = BorderStroke(1.dp, TacticalAmber),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).testTag("simulate_ksea_gps_button")
              ) {
                Text("DEMO KSEA FIX", fontWeight = FontWeight.Bold, fontSize = 11.sp)
              }
            }
          }
        }

        else -> {
          // Idle / Initial state
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = {
                if (locationManager.hasLocationPermission()) {
                  locationManager.requestCurrentLocation()
                  locationManager.startLocationUpdates()
                } else {
                  permissionLauncher.launch(
                    arrayOf(
                      Manifest.permission.ACCESS_FINE_LOCATION,
                      Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                  )
                }
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = TacticalCyan,
                contentColor = DeepAeroNavy
              ),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.weight(1f).testTag("enable_gps_button")
            ) {
              Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("ENABLE LIVE GPS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            OutlinedButton(
              onClick = {
                locationManager.setSimulatedLocation(47.4502, -122.3088, 3000)
              },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = TacticalAmber),
              border = BorderStroke(1.dp, TacticalAmber),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.weight(1f)
            ) {
              Text("KSEA SIMULATION", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
          }
        }
      }
    }
  }
}
