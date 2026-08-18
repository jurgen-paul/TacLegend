package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_waypoints")
data class SavedWaypointEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  val userId: Long,
  val name: String,
  val identifier: String, // e.g., "SEA", "OLY", "KSEA", "SFC/100", "OBS-941"
  val type: String, // "AIRPORT", "VOR", "AIRSPACE_TIER", "OBSTACLE", "VFR_FLYWAY", "TAC_FIX"
  val frequency: String = "",
  val elevationFt: Int = 0,
  val notes: String = "",
  val isFavorite: Boolean = true,
  val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "flight_logs")
data class FlightLogEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  val userId: Long,
  val flightDate: String,
  val departureIcao: String,
  val destinationIcao: String,
  val routeDescription: String,
  val aircraftModel: String,
  val durationHours: Double,
  val landingsCount: Int = 1,
  val approachType: String = "VFR Terminal",
  val remarks: String = "",
  val isNight: Boolean = false,
  val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_records")
data class QuizRecordEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  val userId: Long,
  val category: String,
  val score: Int,
  val totalQuestions: Int,
  val percentage: Int,
  val passed: Boolean,
  val completedAt: Long = System.currentTimeMillis()
)
