package com.example.ui.logbook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.entity.FlightLogEntity
import com.example.data.entity.SavedWaypointEntity
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitSurface
import com.example.ui.theme.CockpitSurfaceVariant
import com.example.ui.theme.DeepAeroNavy
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalHazardRed
import com.example.ui.theme.TacticalRadarGreen
import com.example.ui.theme.TacticalSkyBlue

@Composable
fun PilotLogbookScreen(
  flightLogs: List<FlightLogEntity>,
  savedWaypoints: List<SavedWaypointEntity>,
  totalHours: Double,
  onAddFlightLog: (FlightLogEntity) -> Unit,
  onDeleteFlightLog: (Long) -> Unit,
  onAddCustomWaypoint: (SavedWaypointEntity) -> Unit,
  onDeleteWaypoint: (Long) -> Unit,
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Flight Logs, 1: Saved TAC Waypoints
  var showAddLogDialog by remember { mutableStateOf(false) }
  var showAddWaypointDialog by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(DeepAeroNavy)
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Header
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
              text = "PILOT LOGBOOK & WAYPOINTS",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
            Text(
              text = "Cumulative Total: ${"%.1f".format(totalHours)} Flight Hours",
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
            text = { Text("FLIGHT LOGS (${flightLogs.size})", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            modifier = Modifier.testTag("tab_logs")
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text("TAC BOOKMARKS (${savedWaypoints.size})", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            modifier = Modifier.testTag("tab_saved_waypoints")
          )
        }
      }

      if (selectedTab == 0) {
        if (flightLogs.isEmpty()) {
          EmptyStateView(
            message = "No flight log records found.",
            subtext = "Tap the + button below to log your tactical flight leg."
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("flight_logs_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(flightLogs, key = { it.id }) { log ->
              FlightLogItemCard(
                log = log,
                onDelete = { onDeleteFlightLog(log.id) }
              )
            }
          }
        }
      } else {
        if (savedWaypoints.isEmpty()) {
          EmptyStateView(
            message = "No saved tactical waypoints.",
            subtext = "Bookmark TAC chart symbols or add custom navigation fixes."
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("saved_waypoints_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(savedWaypoints, key = { it.id }) { wp ->
              WaypointItemCard(
                waypoint = wp,
                onDelete = { onDeleteWaypoint(wp.id) }
              )
            }
          }
        }
      }
    }

    // Floating Action Button to add log or waypoint
    FloatingActionButton(
      onClick = {
        if (selectedTab == 0) showAddLogDialog = true else showAddWaypointDialog = true
      },
      containerColor = TacticalAmber,
      contentColor = DeepAeroNavy,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(20.dp)
        .testTag("fab_add_entry")
    ) {
      Icon(Icons.Default.Add, contentDescription = "Add Entry")
    }
  }

  // Add Flight Log Dialog
  if (showAddLogDialog) {
    AddFlightLogModal(
      onDismiss = { showAddLogDialog = false },
      onConfirm = { log ->
        onAddFlightLog(log)
        showAddLogDialog = false
      }
    )
  }

  // Add Custom Waypoint Dialog
  if (showAddWaypointDialog) {
    AddWaypointModal(
      onDismiss = { showAddWaypointDialog = false },
      onConfirm = { wp ->
        onAddCustomWaypoint(wp)
        showAddWaypointDialog = false
      }
    )
  }
}

@Composable
private fun FlightLogItemCard(
  log: FlightLogEntity,
  onDelete: () -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("flight_log_item_${log.id}"),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = CockpitSurface),
    border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(4.dp),
            color = TacticalAmber.copy(alpha = 0.2f),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, TacticalAmber)
          ) {
            Text(
              text = "${log.departureIcao} ➔ ${log.destinationIcao}",
              fontWeight = FontWeight.Bold,
              color = TacticalAmber,
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          Text(
            text = log.flightDate,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
          Icon(Icons.Default.Delete, contentDescription = "Delete Log", tint = TacticalHazardRed.copy(alpha = 0.8f))
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Route: ${log.routeDescription}",
        style = MaterialTheme.typography.bodySmall,
        color = Color.White
      )

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = "Duration: ${log.durationHours} hrs",
          style = MaterialTheme.typography.labelSmall,
          color = TacticalCyan,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Aircraft: ${log.aircraftModel}",
          style = MaterialTheme.typography.labelSmall,
          color = TacticalSkyBlue
        )
        Text(
          text = "Landings: ${log.landingsCount}",
          style = MaterialTheme.typography.labelSmall,
          color = TacticalRadarGreen
        )
      }

      if (log.remarks.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Remarks: ${log.remarks}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 11.sp
        )
      }
    }
  }
}

@Composable
private fun WaypointItemCard(
  waypoint: SavedWaypointEntity,
  onDelete: () -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("waypoint_item_${waypoint.id}"),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = CockpitSurface),
    border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(TacticalAmber.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Default.Place, contentDescription = null, tint = TacticalAmber, modifier = Modifier.size(22.dp))
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = waypoint.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          fontSize = 14.sp
        )
        Text(
          text = "${waypoint.identifier} | ${waypoint.type} | ${waypoint.frequency}",
          style = MaterialTheme.typography.labelSmall,
          color = TacticalCyan
        )
        if (waypoint.notes.isNotBlank()) {
          Text(
            text = waypoint.notes,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            fontSize = 11.sp
          )
        }
      }

      IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
        Icon(Icons.Default.Delete, contentDescription = "Delete Waypoint", tint = TacticalHazardRed.copy(alpha = 0.8f))
      }
    }
  }
}

@Composable
private fun AddFlightLogModal(
  onDismiss: () -> Unit,
  onConfirm: (FlightLogEntity) -> Unit
) {
  var dep by remember { mutableStateOf("KSEA") }
  var dest by remember { mutableStateOf("KPDX") }
  var route by remember { mutableStateOf("KSEA -> OLM VORTAC -> BTG -> KPDX") }
  var duration by remember { mutableStateOf("1.6") }
  var aircraft by remember { mutableStateOf("Cirrus SR22 G6") }
  var landings by remember { mutableStateOf("1") }
  var remarks by remember { mutableStateOf("Standard VFR transition via Flyway corridor") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CockpitSurface,
    title = { Text("RECORD FLIGHT ENTRY", color = TacticalAmber, fontWeight = FontWeight.Bold) },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = dep,
            onValueChange = { dep = it },
            label = { Text("DEP ICAO") },
            modifier = Modifier.weight(1f)
          )
          OutlinedTextField(
            value = dest,
            onValueChange = { dest = it },
            label = { Text("DEST ICAO") },
            modifier = Modifier.weight(1f)
          )
        }

        OutlinedTextField(
          value = route,
          onValueChange = { route = it },
          label = { Text("Route Description") },
          modifier = Modifier.fillMaxWidth()
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = duration,
            onValueChange = { duration = it },
            label = { Text("Duration (hrs)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
          )
          OutlinedTextField(
            value = landings,
            onValueChange = { landings = it },
            label = { Text("Landings") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
          )
        }

        OutlinedTextField(
          value = aircraft,
          onValueChange = { aircraft = it },
          label = { Text("Aircraft Model") },
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = remarks,
          onValueChange = { remarks = it },
          label = { Text("Remarks & Approach Notes") },
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val log = FlightLogEntity(
            userId = 1,
            flightDate = "2026-08-18",
            departureIcao = dep.uppercase(),
            destinationIcao = dest.uppercase(),
            routeDescription = route,
            aircraftModel = aircraft,
            durationHours = duration.toDoubleOrNull() ?: 1.0,
            landingsCount = landings.toIntOrNull() ?: 1,
            remarks = remarks
          )
          onConfirm(log)
        },
        colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = DeepAeroNavy)
      ) {
        Text("LOG FLIGHT", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) { Text("CANCEL", color = Color.White) }
    }
  )
}

@Composable
private fun AddWaypointModal(
  onDismiss: () -> Unit,
  onConfirm: (SavedWaypointEntity) -> Unit
) {
  var name by remember { mutableStateOf("") }
  var ident by remember { mutableStateOf("") }
  var type by remember { mutableStateOf("AIRPORT") }
  var freq by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CockpitSurface,
    title = { Text("SAVE TAC WAYPOINT", color = TacticalCyan, fontWeight = FontWeight.Bold) },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Waypoint Name (e.g. Bainbridge Fix)") },
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = ident,
          onValueChange = { ident = it },
          label = { Text("Identifier / Code (e.g. FIX-BB)") },
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = freq,
          onValueChange = { freq = it },
          label = { Text("Frequency (e.g. 120.10)") },
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Operational Notes / Altitude") },
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val wp = SavedWaypointEntity(
            userId = 1,
            name = name.ifBlank { "Custom Waypoint" },
            identifier = ident.ifBlank { "TAC-FIX" },
            type = type,
            frequency = freq,
            notes = notes
          )
          onConfirm(wp)
        },
        colors = ButtonDefaults.buttonColors(containerColor = TacticalCyan, contentColor = DeepAeroNavy)
      ) {
        Text("SAVE FIX", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) { Text("CANCEL", color = Color.White) }
    }
  )
}

@Composable
private fun EmptyStateView(message: String, subtext: String) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
    Spacer(modifier = Modifier.height(12.dp))
    Text(text = message, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = subtext, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}
