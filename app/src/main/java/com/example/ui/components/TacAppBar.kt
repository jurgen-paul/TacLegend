package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.UserEntity
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitSurface
import com.example.ui.theme.CockpitSurfaceVariant
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalRadarGreen
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TacTopAppBar(
  currentUser: UserEntity?,
  allUsers: List<UserEntity>,
  nightMode: Boolean,
  onToggleNightMode: () -> Unit,
  onSwitchUser: (Long) -> Unit,
  onLogout: () -> Unit,
  onNavigateProfile: () -> Unit,
  modifier: Modifier = Modifier
) {
  var zuluTimeStr by remember { mutableStateOf("") }
  var showUserMenu by remember { mutableStateOf(false) }

  // Update Zulu Time every second
  LaunchedEffect(Unit) {
    val zuluFormatter = SimpleDateFormat("HH:mm:ss'Z'", Locale.US).apply {
      timeZone = TimeZone.getTimeZone("UTC")
    }
    while (true) {
      zuluTimeStr = zuluFormatter.format(Date())
      delay(1000)
    }
  }

  TopAppBar(
    modifier = modifier.testTag("tac_top_app_bar"),
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = CockpitSurface,
      titleContentColor = Color.White
    ),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(TacticalAmber.copy(alpha = 0.2f))
            .border(1.dp, TacticalAmber, RoundedCornerShape(8.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Flight,
            contentDescription = "TacLegend Logo",
            tint = TacticalAmber,
            modifier = Modifier.size(20.dp)
          )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "TAC",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Black,
              color = TacticalAmber,
              letterSpacing = 1.sp
            )
            Text(
              text = "LEGEND",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              letterSpacing = 1.sp
            )
          }

          Text(
            text = currentUser?.callsign ?: "TAC COCKPIT",
            style = MaterialTheme.typography.labelSmall,
            color = TacticalCyan
          )
        }
      }
    },
    actions = {
      // Live Zulu Clock Badge
      Surface(
        shape = RoundedCornerShape(6.dp),
        color = CockpitSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
        modifier = Modifier.padding(end = 4.dp)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(6.dp)
              .clip(CircleShape)
              .background(TacticalRadarGreen)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = zuluTimeStr.ifEmpty { "18:45:00Z" },
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TacticalAmber
          )
        }
      }

      // Night/Day cockpit mode toggle
      IconButton(
        onClick = onToggleNightMode,
        modifier = Modifier.testTag("toggle_night_mode_button")
      ) {
        Icon(
          imageVector = if (nightMode) Icons.Default.LightMode else Icons.Default.DarkMode,
          contentDescription = "Toggle Night Vision Mode",
          tint = if (nightMode) TacticalAmber else Color.White
        )
      }

      // User profile & Switcher Menu
      Box {
        IconButton(
          onClick = { showUserMenu = true },
          modifier = Modifier.testTag("user_profile_menu_button")
        ) {
          Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Aviator Menu",
            tint = TacticalCyan
          )
        }

        DropdownMenu(
          expanded = showUserMenu,
          onDismissRequest = { showUserMenu = false },
          modifier = Modifier
            .background(CockpitSurfaceVariant)
            .border(1.dp, CockpitBorder, RoundedCornerShape(8.dp))
        ) {
          DropdownMenuItem(
            text = {
              Column {
                Text(
                  text = currentUser?.displayName ?: "Aviator",
                  fontWeight = FontWeight.Bold,
                  color = Color.White
                )
                Text(
                  text = currentUser?.pilotRating ?: "VFR Pilot",
                  style = MaterialTheme.typography.labelSmall,
                  color = TacticalCyan
                )
                Text(
                  text = "Base: ${currentUser?.homeBaseIcao ?: "KSEA"} | ${currentUser?.totalFlightHours ?: 0.0} hrs",
                  style = MaterialTheme.typography.labelSmall,
                  color = TacticalAmber
                )
              }
            },
            onClick = {
              showUserMenu = false
              onNavigateProfile()
            }
          )

          if (allUsers.size > 1) {
            DropdownMenuItem(
              leadingIcon = {
                Icon(Icons.Default.SwapHoriz, contentDescription = "Switch Aviator", tint = TacticalAmber)
              },
              text = {
                Text("Switch Aviator Profile", color = Color.White)
              },
              onClick = {
                showUserMenu = false
                val nextUser = allUsers.firstOrNull { it.id != currentUser?.id }
                if (nextUser != null) {
                  onSwitchUser(nextUser.id)
                }
              }
            )
          }

          DropdownMenuItem(
            leadingIcon = {
              Icon(Icons.Default.Logout, contentDescription = "Sign Out", tint = Color(0xFFEF4444))
            },
            text = {
              Text("Sign Out", color = Color(0xFFEF4444))
            },
            onClick = {
              showUserMenu = false
              onLogout()
            }
          )
        }
      }
    }
  )
}
