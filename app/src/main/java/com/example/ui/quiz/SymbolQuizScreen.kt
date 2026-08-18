package com.example.ui.quiz

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AviationCatalog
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
fun SymbolQuizScreen(
  onQuizCompleted: (category: String, score: Int, total: Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val questions = remember { AviationCatalog.QUIZ_QUESTIONS }
  var currentIndex by remember { mutableIntStateOf(0) }
  var selectedAnswerIndex by remember { mutableStateOf<Int?>(null) }
  var answerSubmitted by remember { mutableStateOf(false) }
  var scoreCount by remember { mutableIntStateOf(0) }
  var quizFinished by remember { mutableStateOf(false) }

  val currentQuestion = questions.getOrNull(currentIndex)

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(DeepAeroNavy)
  ) {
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
            text = "TAC MASTERY DRILL",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "FAA Aeronautical Symbology & Regulations Quiz",
            style = MaterialTheme.typography.labelSmall,
            color = TacticalAmber
          )
        }

        if (!quizFinished) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = CockpitSurfaceVariant,
            border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder)
          ) {
            Text(
              text = "Q ${currentIndex + 1} / ${questions.size}",
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = TacticalCyan
            )
          }
        }
      }
    }

    if (quizFinished) {
      // Results View
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp)
          .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        Box(
          modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(TacticalAmber.copy(alpha = 0.2f))
            .border(2.dp, TacticalAmber, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.MilitaryTech,
            contentDescription = "Mastery Score",
            tint = TacticalAmber,
            modifier = Modifier.size(48.dp)
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val pct = if (questions.isNotEmpty()) (scoreCount * 100) / questions.size else 0
        Text(
          text = if (pct >= 80) "MASTERY CERTIFIED!" else "DRILL COMPLETED",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = if (pct >= 80) TacticalRadarGreen else TacticalAmber
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = "You scored $scoreCount out of ${questions.size} ($pct%)",
          style = MaterialTheme.typography.bodyLarge,
          color = Color.White
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
          onClick = {
            currentIndex = 0
            selectedAnswerIndex = null
            answerSubmitted = false
            scoreCount = 0
            quizFinished = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = DeepAeroNavy),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth().testTag("retake_quiz_button")
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("RETAKE MASTERY DRILL", fontWeight = FontWeight.Bold)
        }
      }
    } else if (currentQuestion != null) {
      // Active Question Card
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Card(
          colors = CardDefaults.cardColors(containerColor = CockpitSurface),
          shape = RoundedCornerShape(12.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Surface(
              shape = RoundedCornerShape(4.dp),
              color = TacticalSkyBlue.copy(alpha = 0.2f)
            ) {
              Text(
                text = currentQuestion.category.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TacticalSkyBlue,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = currentQuestion.prompt,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              lineHeight = 22.sp
            )
          }
        }

        // Answer Options
        currentQuestion.options.forEachIndexed { index, option ->
          val isSelected = selectedAnswerIndex == index
          val isCorrect = index == currentQuestion.correctIndex

          val borderColor = when {
            answerSubmitted && isCorrect -> TacticalRadarGreen
            answerSubmitted && isSelected && !isCorrect -> TacticalHazardRed
            isSelected -> TacticalAmber
            else -> CockpitBorder
          }

          val bgColor = when {
            answerSubmitted && isCorrect -> TacticalRadarGreen.copy(alpha = 0.15f)
            answerSubmitted && isSelected && !isCorrect -> TacticalHazardRed.copy(alpha = 0.15f)
            isSelected -> TacticalAmber.copy(alpha = 0.12f)
            else -> CockpitSurface
          }

          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clickable(enabled = !answerSubmitted) {
                selectedAnswerIndex = index
              }
              .testTag("quiz_option_$index"),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = bgColor),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, borderColor)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(24.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) TacticalAmber else CockpitSurfaceVariant)
                  .border(1.dp, if (isSelected) TacticalAmber else CockpitBorder, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = ('A' + index).toString(),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) DeepAeroNavy else Color.White
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Text(
                text = option,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier.weight(1f)
              )

              if (answerSubmitted) {
                if (isCorrect) {
                  Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = TacticalRadarGreen)
                } else if (isSelected) {
                  Icon(Icons.Default.Close, contentDescription = "Incorrect", tint = TacticalHazardRed)
                }
              }
            }
          }
        }

        // Explanation Card when submitted
        AnimatedVisibility(visible = answerSubmitted) {
          Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = CockpitSurfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "FAA REGULATION EXPLANATION",
                style = MaterialTheme.typography.labelSmall,
                color = TacticalAmber,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = currentQuestion.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Action Button
        if (!answerSubmitted) {
          Button(
            onClick = {
              if (selectedAnswerIndex != null) {
                answerSubmitted = true
                if (selectedAnswerIndex == currentQuestion.correctIndex) {
                  scoreCount++
                }
              }
            },
            enabled = selectedAnswerIndex != null,
            colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = DeepAeroNavy),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_answer_button")
          ) {
            Text("VERIFY ANSWER", fontWeight = FontWeight.Bold)
          }
        } else {
          Button(
            onClick = {
              if (currentIndex + 1 < questions.size) {
                currentIndex++
                selectedAnswerIndex = null
                answerSubmitted = false
              } else {
                quizFinished = true
                onQuizCompleted("Airspace & Chart Symbology", scoreCount, questions.size)
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = TacticalCyan, contentColor = DeepAeroNavy),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_question_button")
          ) {
            Text(
              if (currentIndex + 1 < questions.size) "NEXT QUESTION" else "COMPLETE DRILL & VIEW SCORE",
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}
