package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.FlightLogDao
import com.example.data.dao.QuizRecordDao
import com.example.data.dao.SavedWaypointDao
import com.example.data.dao.UserDao
import com.example.data.entity.ActiveSessionEntity
import com.example.data.entity.FlightLogEntity
import com.example.data.entity.QuizRecordEntity
import com.example.data.entity.SavedWaypointEntity
import com.example.data.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
  entities = [
    UserEntity::class,
    ActiveSessionEntity::class,
    SavedWaypointEntity::class,
    FlightLogEntity::class,
    QuizRecordEntity::class
  ],
  version = 1,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao
  abstract fun savedWaypointDao(): SavedWaypointDao
  abstract fun flightLogDao(): FlightLogDao
  abstract fun quizRecordDao(): QuizRecordDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "tac_legend_db"
        )
          .fallbackToDestructiveMigration()
          .addCallback(DatabaseCallback())
          .build()
        INSTANCE = instance
        instance
      }
    }

    private class DatabaseCallback : Callback() {
      override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        INSTANCE?.let { database ->
          CoroutineScope(Dispatchers.IO).launch {
            seedInitialData(database)
          }
        }
      }
    }

    private suspend fun seedInitialData(database: AppDatabase) {
      val userDao = database.userDao()
      val waypointDao = database.savedWaypointDao()
      val logDao = database.flightLogDao()
      val quizDao = database.quizRecordDao()

      // Demo Pilot 1: Pete "Maverick" Mitchell
      val user1Id = userDao.insertUser(
        UserEntity(
          email = "maverick@taclegend.aero",
          passwordHash = "pilot123",
          displayName = "Pete Mitchell",
          callsign = "MAVERICK 01",
          pilotRating = "Commercial Pilot - Multi-Engine / Instrument",
          homeBaseIcao = "KSEA",
          totalFlightHours = 1420.5,
          activeAircraft = "Cirrus SR22 G6 Turbo",
          avatarSeed = "aviator_1",
          nightVisionMode = true
        )
      )

      // Demo Pilot 2: Kara "Starbuck" Thrace
      val user2Id = userDao.insertUser(
        UserEntity(
          email = "starbuck@taclegend.aero",
          passwordHash = "pilot123",
          displayName = "Kara Thrace",
          callsign = "VIPER 1",
          pilotRating = "Military Tactical Aviator / TAC Officer",
          homeBaseIcao = "KLAX",
          totalFlightHours = 890.0,
          activeAircraft = "F/A-18F Super Hornet",
          avatarSeed = "aviator_2",
          nightVisionMode = true
        )
      )

      // Set default active session to Maverick for instant out-of-the-box immersion
      userDao.setActiveSession(
        ActiveSessionEntity(
          id = 1,
          userId = user1Id,
          email = "maverick@taclegend.aero",
          token = "session_token_tac_001",
          lastActiveTime = System.currentTimeMillis()
        )
      )

      // Seed Initial Saved Waypoints for User 1
      waypointDao.insertWaypoint(
        SavedWaypointEntity(
          userId = user1Id,
          name = "Seattle-Tacoma Class B Airspace Tier 1",
          identifier = "KSEA SFC/100",
          type = "AIRSPACE_TIER",
          frequency = "119.20 (Sea-Tac TWR)",
          elevationFt = 433,
          notes = "Surface to 10,000' MSL. Mandatory ATC clearance prior to entry. Mode C Transponder + ADS-B Out required.",
          isFavorite = true
        )
      )

      waypointDao.insertWaypoint(
        SavedWaypointEntity(
          userId = user1Id,
          name = "Olympia VORTAC",
          identifier = "OLM 113.40",
          type = "VOR",
          frequency = "113.40 MHz Ch 81",
          elevationFt = 208,
          notes = "High-accuracy tactical VOR/DME navigation radial. Key fix for South TAC arrival corridors.",
          isFavorite = true
        )
      )

      waypointDao.insertWaypoint(
        SavedWaypointEntity(
          userId = user1Id,
          name = "Elliott Bay VFR Flyway Transition",
          identifier = "FLYWAY 3500",
          type = "VFR_FLYWAY",
          frequency = "120.10 (Seattle Approach)",
          elevationFt = 3500,
          notes = "Recommended VFR Flyway routing at 3,500' MSL. Avoid heavy jet wake turbulence west of Sea-Tac.",
          isFavorite = true
        )
      )

      waypointDao.insertWaypoint(
        SavedWaypointEntity(
          userId = user1Id,
          name = "Cougar Mountain Broadcast Towers",
          identifier = "OBS-1549",
          type = "OBSTACLE",
          frequency = "FSS 122.20",
          elevationFt = 1549,
          notes = "Group obstruction with high-intensity flashing strobes. Top MSL: 1,549 ft (AGL: 420 ft).",
          isFavorite = false
        )
      )

      // Seed Initial Flight Logs for User 1
      logDao.insertFlightLog(
        FlightLogEntity(
          userId = user1Id,
          flightDate = "2026-08-14",
          departureIcao = "KBFI",
          destinationIcao = "KSEA",
          routeDescription = "Boeing Field (KBFI) -> V120 -> Sea-Tac Terminal Area (KSEA) via VFR Flyway",
          aircraftModel = "Cirrus SR22 G6",
          durationHours = 1.4,
          landingsCount = 2,
          approachType = "ILS/Visual Rwy 16L",
          remarks = "Smooth Class B transition, practiced TAC visual reporting point recognition over Elliott Bay.",
          isNight = false
        )
      )

      logDao.insertFlightLog(
        FlightLogEntity(
          userId = user1Id,
          flightDate = "2026-08-10",
          departureIcao = "KSEA",
          destinationIcao = "KPDX",
          routeDescription = "Sea-Tac (KSEA) -> OLM VORTAC -> BTG VOR -> Portland Intl (KPDX)",
          aircraftModel = "Cirrus SR22 G6",
          durationHours = 1.8,
          landingsCount = 1,
          approachType = "RNAV GPS Rwy 28R",
          remarks = "Night IFR cross country, verified all MEF quadrant minimums over Cascade foothills.",
          isNight = true
        )
      )

      // Seed Initial Quiz Record for User 1
      quizDao.insertQuizRecord(
        QuizRecordEntity(
          userId = user1Id,
          category = "Airspace & Boundaries",
          score = 10,
          totalQuestions = 10,
          percentage = 100,
          passed = true
        )
      )
    }
  }
}
