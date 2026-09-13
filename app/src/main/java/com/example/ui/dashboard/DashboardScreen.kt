package com.example.ui.dashboard

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.location.CockpitGpsCoordinateCard
import com.example.location.TacLocationManager
import com.example.model.AviationCatalog
import com.example.model.TacSymbol
import com.example.ui.calculator.TacticalCalculatorScreen
import com.example.ui.components.InteractiveTacMap
import com.example.ui.components.MetarWeatherCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacSymbolCanvas
import com.example.ui.components.TacTopAppBar
import com.example.ui.components.TelemetryStatCard
import com.example.ui.legend.LegendBrowserScreen
import com.example.ui.legend.SymbolDetailDialog
import com.example.ui.logbook.PilotLogbookScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.quiz.SymbolQuizScreen
import com.example.ui.theme.AirspaceClassBBlue
import com.example.ui.theme.AirspaceClassCMagenta
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitSurface
import com.example.ui.theme.CockpitSurfaceVariant
import com.example.ui.theme.DeepAeroNavy
import com.example.ui.theme.NavAidIndigo
import com.example.ui.theme.ObstacleAmber
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalRadarGreen
import com.example.ui.theme.TacticalSkyBlue

@Composable
fun DashboardScreen(
  viewModel: DashboardViewModel,
  onLogoutToAuth: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val locationManager = remember { TacLocationManager(context) }

  val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
  val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val nightMode by viewModel.nightMode.collectAsStateWithLifecycle()
  val savedWaypoints by viewModel.savedWaypoints.collectAsStateWithLifecycle()
  val flightLogs by viewModel.flightLogs.collectAsStateWithLifecycle()
  val quizRecords by viewModel.quizRecords.collectAsStateWithLifecycle()
  val totalHours by viewModel.totalFlightHours.collectAsStateWithLifecycle()

  var showProfileScreen by remember { mutableStateOf(false) }
  var quickInspectSymbol by remember { mutableStateOf<TacSymbol?>(null) }

  Scaffold(
    modifier = modifier.fillMaxSize().testTag("dashboard_scaffold"),
    topBar = {
      TacTopAppBar(
        currentUser = currentUser,
        allUsers = allUsers,
        nightMode = nightMode,
        onToggleNightMode = { viewModel.toggleNightMode() },
        onSwitchUser = { viewModel.switchUser(it) },
        onLogout = {
          viewModel.logout()
          onLogoutToAuth()
        },
        onNavigateProfile = { showProfileScreen = !showProfileScreen }
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = CockpitSurface,
        contentColor = TacticalAmber,
        modifier = Modifier.testTag("cockpit_navigation_bar")
      ) {
        val navItems = listOf(
          Triple(0, "Cockpit HUD", Icons.Default.Explore),
          Triple(1, "TAC Legend", Icons.Default.Layers),
          Triple(2, "Flight E6B", Icons.Default.Calculate),
          Triple(3, "Drill Quiz", Icons.Default.Quiz),
          Triple(4, "Logbook", Icons.Default.FlightTakeoff)
        )

        navItems.forEach { (index, title, icon) ->
          val isSelected = selectedTab == index && !showProfileScreen
          NavigationBarItem(
            selected = isSelected,
            onClick = {
              showProfileScreen = false
              viewModel.selectTab(index)
            },
            icon = { Icon(icon, contentDescription = title) },
            label = {
              Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = DeepAeroNavy,
              selectedTextColor = TacticalAmber,
              indicatorColor = TacticalAmber,
              unselectedIconColor = Color.White.copy(alpha = 0.7f),
              unselectedTextColor = Color.White.copy(alpha = 0.7f)
            ),
            modifier = Modifier.testTag("nav_item_$index")
          )
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(DeepAeroNavy)
    ) {
      if (showProfileScreen) {
        ProfileScreen(
          user = currentUser,
          quizRecords = quizRecords,
          onUpdateProfile = { viewModel.updateProfile(it) }
        )
      } else {
        Crossfade(targetState = selectedTab, label = "TabCrossfade") { tab ->
          when (tab) {
            0 -> CockpitHudOverviewTab(
              locationManager = locationManager,
              totalHours = totalHours,
              waypointsCount = savedWaypoints.size,
              flightLogsCount = flightLogs.size,
              onSavePoi = { viewModel.savePoiAsWaypoint(it) },
              onInspectSymbol = { quickInspectSymbol = it },
              onNavigateTab = { viewModel.selectTab(it) }
            )

            1 -> LegendBrowserScreen(
              onSaveSymbolAsWaypoint = { viewModel.saveSymbolAsWaypoint(it) }
            )

            2 -> TacticalCalculatorScreen()

            3 -> SymbolQuizScreen(
              onQuizCompleted = { cat, score, total ->
                viewModel.recordQuizResult(cat, score, total)
              }
            )

            4 -> PilotLogbookScreen(
              flightLogs = flightLogs,
              savedWaypoints = savedWaypoints,
              totalHours = totalHours,
              onAddFlightLog = { viewModel.addFlightLog(it) },
              onDeleteFlightLog = { viewModel.deleteFlightLog(it) },
              onAddCustomWaypoint = { viewModel.addCustomWaypoint(it) },
              onDeleteWaypoint = { viewModel.deleteWaypoint(it) }
            )
          }
        }
      }
    }
  }

  // Quick Detail Dialog
  quickInspectSymbol?.let { symbol ->
    SymbolDetailDialog(
      symbol = symbol,
      onDismiss = { quickInspectSymbol = null },
      onSave = {
        viewModel.saveSymbolAsWaypoint(symbol)
        quickInspectSymbol = null
      }
    )
  }
}

@Composable
private fun CockpitHudOverviewTab(
  locationManager: TacLocationManager,
  totalHours: Double,
  waypointsCount: Int,
  flightLogsCount: Int,
  onSavePoi: (com.example.ui.components.ChartPoi) -> Unit,
  onInspectSymbol: (TacSymbol) -> Unit,
  onNavigateTab: (Int) -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Quick Stat Metrics Grid
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      TelemetryStatCard(
        title = "Total Hours",
        value = "%.1f".format(totalHours),
        subtext = "$flightLogsCount log records",
        icon = Icons.Default.Schedule,
        accentColor = TacticalAmber,
        modifier = Modifier.weight(1f),
        onClick = { onNavigateTab(4) }
      )

      TelemetryStatCard(
        title = "Saved Fixes",
        value = "$waypointsCount",
        subtext = "TAC Bookmarks",
        icon = Icons.Default.Bookmark,
        accentColor = TacticalCyan,
        modifier = Modifier.weight(1f),
        onClick = { onNavigateTab(4) }
      )

      TelemetryStatCard(
        title = "Airspace",
        value = "Class B",
        subtext = "SFC to 100",
        icon = Icons.Default.Shield,
        accentColor = TacticalSkyBlue,
        modifier = Modifier.weight(1f),
        onClick = { onNavigateTab(1) }
      )
    }

    // Live GPS Coordinates Card
    SectionHeader(
      title = "LIVE GPS POSITION & TELEMETRY",
      subtitle = "Current aeronautical coordinates (DMS & decimal) & airspace boundary proximity"
    )

    CockpitGpsCoordinateCard(
      locationManager = locationManager
    )

    // Interactive TAC Map Radar
    SectionHeader(
      title = "SEATTLE TAC RADAR VIEWER",
      subtitle = "Pinch to zoom, pan, and tap POIs for airspace clearance & comms"
    )

    InteractiveTacMap(
      modifier = Modifier
        .fillMaxWidth()
        .height(300.dp)
        .testTag("interactive_tac_map"),
      onSavePoi = onSavePoi
    )

    // Real-Time Terminal METAR Weather
    SectionHeader(
      title = "TERMINAL AERODROME METAR",
      subtitle = "Live altimeter, surface winds & VFR flight category"
    )

    MetarWeatherCard()

    // Quick Symbology Reference Carousel
    SectionHeader(
      title = "KEY TAC SYMBOLS",
      subtitle = "Tap for instant FAA regulation breakdown",
      actionText = "VIEW ALL",
      onActionClick = { onNavigateTab(1) }
    )

    val highlightSymbols = remember {
      AviationCatalog.SYMBOLS.take(6)
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      highlightSymbols.take(3).forEach { symbol ->
        QuickSymbolMiniCard(
          symbol = symbol,
          modifier = Modifier.weight(1f),
          onClick = { onInspectSymbol(symbol) }
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      highlightSymbols.drop(3).take(3).forEach { symbol ->
        QuickSymbolMiniCard(
          symbol = symbol,
          modifier = Modifier.weight(1f),
          onClick = { onInspectSymbol(symbol) }
        )
      }
    }
  }
}

@Composable
private fun QuickSymbolMiniCard(
  symbol: TacSymbol,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(10.dp),
    colors = CardDefaults.cardColors(containerColor = CockpitSurface),
    border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
    modifier = modifier.clickable { onClick() }
  ) {
    Column(
      modifier = Modifier
        .padding(10.dp)
        .fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(CockpitSurfaceVariant),
        contentAlignment = Alignment.Center
      ) {
        TacSymbolCanvas(
          renderType = symbol.renderType,
          modifier = Modifier.size(36.dp)
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = symbol.codeName,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1
      )
    }
  }
}
