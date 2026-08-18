package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  val email: String,
  val passwordHash: String,
  val displayName: String,
  val callsign: String,
  val pilotRating: String, // e.g. "Commercial Multi-IFR", "Private Pilot VFR", "Military TAC Aviator", "Student Pilot", "sUAS Drone Operator"
  val homeBaseIcao: String, // e.g. "KSEA", "KSFO", "KLAX", "KDEN"
  val totalFlightHours: Double = 0.0,
  val activeAircraft: String = "Cessna 172SP Skyhawk",
  val avatarSeed: String = "aviator_1",
  val nightVisionMode: Boolean = true,
  val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "active_session")
data class ActiveSessionEntity(
  @PrimaryKey
  val id: Int = 1,
  val userId: Long,
  val email: String,
  val token: String,
  val lastActiveTime: Long = System.currentTimeMillis()
)
