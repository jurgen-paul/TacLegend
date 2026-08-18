package com.example.ui.profile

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.QuizRecordEntity
import com.example.data.entity.UserEntity
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitSurface
import com.example.ui.theme.CockpitSurfaceVariant
import com.example.ui.theme.DeepAeroNavy
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalRadarGreen
import com.example.ui.theme.TacticalSkyBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
  user: UserEntity?,
  quizRecords: List<QuizRecordEntity>,
  onUpdateProfile: (UserEntity) -> Unit,
  modifier: Modifier = Modifier
) {
  var isEditing by remember { mutableStateOf(false) }
  var displayName by remember(user) { mutableStateOf(user?.displayName ?: "") }
  var callsign by remember(user) { mutableStateOf(user?.callsign ?: "") }
  var homeBase by remember(user) { mutableStateOf(user?.homeBaseIcao ?: "") }
  var rating by remember(user) { mutableStateOf(user?.pilotRating ?: "") }
  var aircraft by remember(user) { mutableStateOf(user?.activeAircraft ?: "") }

  val dateFormatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(DeepAeroNavy)
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Aviator ID Badge Card
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = CockpitSurface),
      border = androidx.compose.foundation.BorderStroke(1.dp, TacticalAmber),
      modifier = Modifier.fillMaxWidth().testTag("profile_badge_card")
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(TacticalAmber.copy(alpha = 0.2f))
                .border(2.dp, TacticalAmber, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Pilot Avatar",
                tint = TacticalAmber,
                modifier = Modifier.size(32.dp)
              )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
              Text(
                text = user?.displayName ?: "Aviator",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White
              )
              Text(
                text = user?.callsign ?: "TAC CALLSIGN",
                style = MaterialTheme.typography.labelSmall,
                color = TacticalCyan,
                fontWeight = FontWeight.Bold
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(6.dp),
            color = TacticalRadarGreen.copy(alpha = 0.2f),
            border = androidx.compose.foundation.BorderStroke(1.dp, TacticalRadarGreen)
          ) {
            Text(
              text = "ACTIVE",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Black,
              color = TacticalRadarGreen,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column {
            Text("PILOT RATING", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(user?.pilotRating ?: "VFR", color = Color.White, fontWeight = FontWeight.SemiBold)
          }

          Column {
            Text("HOME BASE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(user?.homeBaseIcao ?: "KSEA", color = TacticalAmber, fontWeight = FontWeight.Bold)
          }

          Column {
            Text("FLIGHT HOURS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${"%.1f".format(user?.totalFlightHours ?: 0.0)} hrs", color = TacticalCyan, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Editable Aviator Settings
    Card(
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = CockpitSurface),
      border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "COCKPIT PROFILE PARAMETERS",
            style = MaterialTheme.typography.labelSmall,
            color = TacticalAmber,
            fontWeight = FontWeight.Bold
          )

          Button(
            onClick = {
              if (isEditing && user != null) {
                val updated = user.copy(
                  displayName = displayName,
                  callsign = callsign,
                  homeBaseIcao = homeBase,
                  pilotRating = rating,
                  activeAircraft = aircraft
                )
                onUpdateProfile(updated)
              }
              isEditing = !isEditing
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isEditing) TacticalRadarGreen else CockpitSurfaceVariant,
              contentColor = if (isEditing) DeepAeroNavy else Color.White
            ),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.testTag("edit_save_profile_button")
          ) {
            Icon(if (isEditing) Icons.Default.Check else Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isEditing) "SAVE" else "EDIT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = displayName,
          onValueChange = { displayName = it },
          label = { Text("Aviator Name") },
          enabled = isEditing,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TacticalAmber,
            unfocusedBorderColor = CockpitBorder,
            disabledBorderColor = CockpitBorder.copy(alpha = 0.5f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            disabledTextColor = Color.White
          ),
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = callsign,
            onValueChange = { callsign = it },
            label = { Text("Callsign") },
            enabled = isEditing,
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = TacticalAmber,
              unfocusedBorderColor = CockpitBorder,
              disabledBorderColor = CockpitBorder.copy(alpha = 0.5f),
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              disabledTextColor = Color.White
            ),
            modifier = Modifier.weight(1f)
          )

          OutlinedTextField(
            value = homeBase,
            onValueChange = { homeBase = it },
            label = { Text("Base ICAO") },
            enabled = isEditing,
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = TacticalAmber,
              unfocusedBorderColor = CockpitBorder,
              disabledBorderColor = CockpitBorder.copy(alpha = 0.5f),
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              disabledTextColor = Color.White
            ),
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = aircraft,
          onValueChange = { aircraft = it },
          label = { Text("Primary Aircraft") },
          enabled = isEditing,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TacticalAmber,
            unfocusedBorderColor = CockpitBorder,
            disabledBorderColor = CockpitBorder.copy(alpha = 0.5f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            disabledTextColor = Color.White
          ),
          modifier = Modifier.fillMaxWidth()
        )
      }
    }

    // Quiz Mastery Drill History
    Card(
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = CockpitSurface),
      border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = TacticalAmber, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "TAC DRILL MASTERY HISTORY",
            style = MaterialTheme.typography.labelSmall,
            color = TacticalAmber,
            fontWeight = FontWeight.Bold
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (quizRecords.isEmpty()) {
          Text(
            text = "No drill sessions completed yet. Head to the Quiz Drill tab to practice!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        } else {
          quizRecords.forEach { record ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(record.category, style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(
                  text = dateFormatter.format(Date(record.completedAt)),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Surface(
                shape = RoundedCornerShape(4.dp),
                color = if (record.percentage >= 80) TacticalRadarGreen.copy(alpha = 0.2f) else TacticalAmber.copy(alpha = 0.2f)
              ) {
                Text(
                  text = "${record.score}/${record.totalQuestions} (${record.percentage}%)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (record.percentage >= 80) TacticalRadarGreen else TacticalAmber,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}
