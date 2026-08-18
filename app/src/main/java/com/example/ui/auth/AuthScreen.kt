package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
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
fun AuthScreen(
  viewModel: AuthViewModel,
  onAuthSuccess: () -> Unit,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: Sign In, 1: Register

  // Sign In state
  var loginEmail by remember { mutableStateOf("maverick@taclegend.aero") }
  var loginPassword by remember { mutableStateOf("pilot123") }

  // Register state
  var regEmail by remember { mutableStateOf("") }
  var regPassword by remember { mutableStateOf("") }
  var regDisplayName by remember { mutableStateOf("") }
  var regCallsign by remember { mutableStateOf("") }
  var regRating by remember { mutableStateOf("Private Pilot VFR") }
  var regHomeBase by remember { mutableStateOf("KSEA") }
  var regAircraft by remember { mutableStateOf("Cessna 172SP") }

  LaunchedEffect(uiState, activeSession) {
    if (uiState is AuthUiState.Success || activeSession != null) {
      onAuthSuccess()
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(DeepAeroNavy)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(16.dp))

      // Cockpit Hero Banner / Badge
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(150.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(CockpitSurfaceVariant)
          .border(1.dp, CockpitBorder, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
      ) {
        Image(
          painter = painterResource(id = R.drawable.hero_tac_cockpit),
          contentDescription = "Tactical Cockpit HUD",
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop
        )

        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(CockpitSurface.copy(alpha = 0.55f))
        )

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(16.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Flight,
              contentDescription = null,
              tint = TacticalAmber,
              modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "TACLEGEND",
              style = MaterialTheme.typography.displayMedium,
              fontWeight = FontWeight.Black,
              color = Color.White,
              letterSpacing = 2.sp
            )
          }

          Text(
            text = "TACTICAL TERMINAL AREA CHART & PILOT HUD",
            style = MaterialTheme.typography.labelSmall,
            color = TacticalCyan,
            letterSpacing = 1.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Auth Mode Switcher Tab
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = CockpitSurface,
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
          .clip(RoundedCornerShape(12.dp))
          .border(1.dp, CockpitBorder, RoundedCornerShape(12.dp))
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = {
            selectedTab = 0
            viewModel.clearError()
          },
          text = {
            Text(
              "SIGN IN",
              fontWeight = FontWeight.Bold,
              color = if (selectedTab == 0) TacticalAmber else Color.White.copy(alpha = 0.7f)
            )
          },
          modifier = Modifier.testTag("tab_signin")
        )
        Tab(
          selected = selectedTab == 1,
          onClick = {
            selectedTab = 1
            viewModel.clearError()
          },
          text = {
            Text(
              "NEW AVIATOR",
              fontWeight = FontWeight.Bold,
              color = if (selectedTab == 1) TacticalAmber else Color.White.copy(alpha = 0.7f)
            )
          },
          modifier = Modifier.testTag("tab_register")
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Error banner
      if (uiState is AuthUiState.Error) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = TacticalHazardRed.copy(alpha = 0.2f),
          border = androidx.compose.foundation.BorderStroke(1.dp, TacticalHazardRed),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
        ) {
          Text(
            text = (uiState as AuthUiState.Error).message,
            color = TacticalHazardRed,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
          )
        }
      }

      // Tab Content
      if (selectedTab == 0) {
        // Sign In Form
        Card(
          colors = CardDefaults.cardColors(containerColor = CockpitSurface),
          shape = RoundedCornerShape(16.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "AVIATOR CREDENTIALS",
              style = MaterialTheme.typography.labelSmall,
              color = TacticalAmber,
              letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = loginEmail,
              onValueChange = { loginEmail = it },
              label = { Text("Aviator Email or Callsign") },
              leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = TacticalCyan) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TacticalAmber,
                unfocusedBorderColor = CockpitBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("login_email_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = loginPassword,
              onValueChange = { loginPassword = it },
              label = { Text("Password") },
              leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TacticalCyan) },
              singleLine = true,
              visualTransformation = PasswordVisualTransformation(),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TacticalAmber,
                unfocusedBorderColor = CockpitBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
              onClick = { viewModel.login(loginEmail, loginPassword) },
              enabled = uiState !is AuthUiState.Loading,
              colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = DeepAeroNavy),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("login_submit_button")
            ) {
              if (uiState is AuthUiState.Loading) {
                CircularProgressIndicator(color = DeepAeroNavy, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
              } else {
                Text("AUTHENTICATE & ENTER COCKPIT", fontWeight = FontWeight.Bold)
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Demo Aviator Logins
            Text(
              text = "QUICK DEMO AVIATORS",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedButton(
                onClick = {
                  loginEmail = "maverick@taclegend.aero"
                  loginPassword = "pilot123"
                  viewModel.quickLoginDemo(loginEmail)
                },
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.5f)),
                modifier = Modifier
                  .weight(1f)
                  .testTag("demo_pilot_maverick")
              ) {
                Text("Maverick (IFR)", fontSize = 11.sp, color = TacticalAmber)
              }

              OutlinedButton(
                onClick = {
                  loginEmail = "starbuck@taclegend.aero"
                  loginPassword = "pilot123"
                  viewModel.quickLoginDemo(loginEmail)
                },
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalSkyBlue.copy(alpha = 0.5f)),
                modifier = Modifier
                  .weight(1f)
                  .testTag("demo_pilot_starbuck")
              ) {
                Text("Starbuck (TAC)", fontSize = 11.sp, color = TacticalSkyBlue)
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
              onClick = { viewModel.loginAsGuest() },
              shape = RoundedCornerShape(8.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, TacticalCyan.copy(alpha = 0.6f)),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("guest_mode_button")
            ) {
              Icon(Icons.Default.Shield, contentDescription = null, tint = TacticalCyan, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("CONTINUE AS GUEST / OBSERVER", color = TacticalCyan, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
          }
        }
      } else {
        // Register Form
        Card(
          colors = CardDefaults.cardColors(containerColor = CockpitSurface),
          shape = RoundedCornerShape(16.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "PILOT REGISTRATION & RATINGS",
              style = MaterialTheme.typography.labelSmall,
              color = TacticalAmber,
              letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = regDisplayName,
              onValueChange = { regDisplayName = it },
              label = { Text("Full Name (e.g. Alex Hunter)") },
              leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TacticalCyan) },
              singleLine = true,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TacticalAmber,
                unfocusedBorderColor = CockpitBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_name_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = regCallsign,
              onValueChange = { regCallsign = it },
              label = { Text("Tactical Callsign (e.g. FALCON 07)") },
              leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = TacticalAmber) },
              singleLine = true,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TacticalAmber,
                unfocusedBorderColor = CockpitBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_callsign_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = regEmail,
              onValueChange = { regEmail = it },
              label = { Text("Aviator Email") },
              leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = TacticalCyan) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TacticalAmber,
                unfocusedBorderColor = CockpitBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_email_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = regPassword,
              onValueChange = { regPassword = it },
              label = { Text("Password") },
              leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TacticalCyan) },
              singleLine = true,
              visualTransformation = PasswordVisualTransformation(),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TacticalAmber,
                unfocusedBorderColor = CockpitBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_password_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedTextField(
                value = regHomeBase,
                onValueChange = { regHomeBase = it },
                label = { Text("Base ICAO") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = TacticalAmber,
                  unfocusedBorderColor = CockpitBorder,
                  focusedTextColor = Color.White,
                  unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                  .weight(1f)
                  .testTag("reg_homebase_input")
              )

              OutlinedTextField(
                value = regAircraft,
                onValueChange = { regAircraft = it },
                label = { Text("Primary Aircraft") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = TacticalAmber,
                  unfocusedBorderColor = CockpitBorder,
                  focusedTextColor = Color.White,
                  unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                  .weight(1.5f)
                  .testTag("reg_aircraft_input")
              )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
              onClick = {
                viewModel.register(
                  email = regEmail,
                  pass = regPassword,
                  displayName = regDisplayName,
                  callsign = regCallsign,
                  rating = regRating,
                  homeBase = regHomeBase,
                  aircraft = regAircraft
                )
              },
              enabled = uiState !is AuthUiState.Loading,
              colors = ButtonDefaults.buttonColors(containerColor = TacticalCyan, contentColor = DeepAeroNavy),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("register_submit_button")
            ) {
              if (uiState is AuthUiState.Loading) {
                CircularProgressIndicator(color = DeepAeroNavy, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
              } else {
                Text("CREATE PILOT PROFILE", fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}
