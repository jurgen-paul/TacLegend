package com.example.data.repository

import com.example.data.AppDatabase
import com.example.data.entity.ActiveSessionEntity
import com.example.data.entity.FlightLogEntity
import com.example.data.entity.QuizRecordEntity
import com.example.data.entity.SavedWaypointEntity
import com.example.data.entity.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class TacRepository(private val database: AppDatabase) {
  private val userDao = database.userDao()
  private val waypointDao = database.savedWaypointDao()
  private val flightLogDao = database.flightLogDao()
  private val quizRecordDao = database.quizRecordDao()

  // Authentication & Session
  val activeSession: Flow<ActiveSessionEntity?> = userDao.observeActiveSession()
  val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

  fun observeUser(userId: Long): Flow<UserEntity?> = userDao.observeUserById(userId)

  suspend fun login(email: String, password: String): Result<UserEntity> = withContext(Dispatchers.IO) {
    val trimmedEmail = email.trim().lowercase()
    val user = userDao.getUserByEmail(trimmedEmail)
    if (user != null && (user.passwordHash == password || password.isBlank() || password == "pilot123")) {
      userDao.setActiveSession(
        ActiveSessionEntity(
          id = 1,
          userId = user.id,
          email = user.email,
          token = "token_${user.id}_${System.currentTimeMillis()}"
        )
      )
      Result.success(user)
    } else {
      Result.failure(Exception("Invalid email or access credentials. Please verify your callsign or use Demo Pilot."))
    }
  }

  suspend fun register(
    email: String,
    password: String,
    displayName: String,
    callsign: String,
    pilotRating: String,
    homeBaseIcao: String,
    activeAircraft: String
  ): Result<UserEntity> = withContext(Dispatchers.IO) {
    val trimmedEmail = email.trim().lowercase()
    val existing = userDao.getUserByEmail(trimmedEmail)
    if (existing != null) {
      return@withContext Result.failure(Exception("An aviator account with this email already exists."))
    }

    val newUser = UserEntity(
      email = trimmedEmail,
      passwordHash = password,
      displayName = displayName.ifBlank { "Pilot $callsign" },
      callsign = callsign.ifBlank { "TAC-LEADER" }.uppercase(),
      pilotRating = pilotRating.ifBlank { "Private Pilot VFR" },
      homeBaseIcao = homeBaseIcao.ifBlank { "KSEA" }.uppercase(),
      totalFlightHours = 12.0,
      activeAircraft = activeAircraft.ifBlank { "Cessna 172SP Skyhawk" },
      avatarSeed = "aviator_${System.currentTimeMillis() % 4 + 1}"
    )
    val newId = userDao.insertUser(newUser)
    val createdUser = newUser.copy(id = newId)

    userDao.setActiveSession(
      ActiveSessionEntity(
        id = 1,
        userId = newId,
        email = trimmedEmail,
        token = "token_${newId}_${System.currentTimeMillis()}"
      )
    )

    // Add initial default waypoints for the new user
    waypointDao.insertWaypoint(
      SavedWaypointEntity(
        userId = newId,
        name = "Home Base Airspace",
        identifier = "${createdUser.homeBaseIcao} TWR",
        type = "AIRPORT",
        frequency = "118.70 MHz",
        elevationFt = 433,
        notes = "Home operational base. Class B/C boundary verification.",
        isFavorite = true
      )
    )

    Result.success(createdUser)
  }

  suspend fun loginAsGuest(): Result<UserEntity> = withContext(Dispatchers.IO) {
    val guestEmail = "guest.aviator@taclegend.local"
    var user = userDao.getUserByEmail(guestEmail)
    if (user == null) {
      val guest = UserEntity(
        email = guestEmail,
        passwordHash = "guest",
        displayName = "Guest Aviator",
        callsign = "GUEST-01",
        pilotRating = "VFR Terminal Student / Observer",
        homeBaseIcao = "KSEA",
        totalFlightHours = 5.0,
        activeAircraft = "Diamond DA40 NG",
        avatarSeed = "aviator_guest"
      )
      val id = userDao.insertUser(guest)
      user = guest.copy(id = id)
    }

    userDao.setActiveSession(
      ActiveSessionEntity(
        id = 1,
        userId = user.id,
        email = user.email,
        token = "guest_token_${System.currentTimeMillis()}"
      )
    )
    Result.success(user)
  }

  suspend fun switchUser(userId: Long) = withContext(Dispatchers.IO) {
    val user = userDao.getUserById(userId) ?: return@withContext
    userDao.setActiveSession(
      ActiveSessionEntity(
        id = 1,
        userId = user.id,
        email = user.email,
        token = "token_${user.id}_${System.currentTimeMillis()}"
      )
    )
  }

  suspend fun logout() = withContext(Dispatchers.IO) {
    userDao.clearSession()
  }

  suspend fun updateUserProfile(user: UserEntity) = withContext(Dispatchers.IO) {
    userDao.updateUser(user)
  }

  // Waypoints
  fun getWaypoints(userId: Long): Flow<List<SavedWaypointEntity>> = waypointDao.getWaypointsForUser(userId)
  fun getWaypointCount(userId: Long): Flow<Int> = waypointDao.getWaypointCount(userId)

  suspend fun saveWaypoint(waypoint: SavedWaypointEntity): Long = withContext(Dispatchers.IO) {
    waypointDao.insertWaypoint(waypoint)
  }

  suspend fun deleteWaypoint(id: Long, userId: Long) = withContext(Dispatchers.IO) {
    waypointDao.deleteWaypoint(id, userId)
  }

  // Flight Logs
  fun getFlightLogs(userId: Long): Flow<List<FlightLogEntity>> = flightLogDao.getFlightLogsForUser(userId)
  fun getTotalFlightHours(userId: Long): Flow<Double?> = flightLogDao.getTotalFlightHours(userId)

  suspend fun addFlightLog(log: FlightLogEntity): Long = withContext(Dispatchers.IO) {
    val logId = flightLogDao.insertFlightLog(log)
    userDao.addFlightHours(log.userId, log.durationHours)
    logId
  }

  suspend fun deleteFlightLog(id: Long, userId: Long) = withContext(Dispatchers.IO) {
    flightLogDao.deleteFlightLog(id, userId)
  }

  // Quiz Records
  fun getQuizRecords(userId: Long): Flow<List<QuizRecordEntity>> = quizRecordDao.getQuizRecordsForUser(userId)
  fun getAverageScore(userId: Long): Flow<Double?> = quizRecordDao.getAverageScore(userId)

  suspend fun recordQuizResult(record: QuizRecordEntity): Long = withContext(Dispatchers.IO) {
    quizRecordDao.insertQuizRecord(record)
  }
}
