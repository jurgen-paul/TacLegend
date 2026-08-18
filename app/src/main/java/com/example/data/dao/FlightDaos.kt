package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entity.FlightLogEntity
import com.example.data.entity.QuizRecordEntity
import com.example.data.entity.SavedWaypointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedWaypointDao {
  @Query("SELECT * FROM saved_waypoints WHERE userId = :userId ORDER BY createdAt DESC")
  fun getWaypointsForUser(userId: Long): Flow<List<SavedWaypointEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertWaypoint(waypoint: SavedWaypointEntity): Long

  @Query("DELETE FROM saved_waypoints WHERE id = :id AND userId = :userId")
  suspend fun deleteWaypoint(id: Long, userId: Long)

  @Query("SELECT COUNT(*) FROM saved_waypoints WHERE userId = :userId")
  fun getWaypointCount(userId: Long): Flow<Int>
}

@Dao
interface FlightLogDao {
  @Query("SELECT * FROM flight_logs WHERE userId = :userId ORDER BY createdAt DESC")
  fun getFlightLogsForUser(userId: Long): Flow<List<FlightLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFlightLog(log: FlightLogEntity): Long

  @Query("DELETE FROM flight_logs WHERE id = :id AND userId = :userId")
  suspend fun deleteFlightLog(id: Long, userId: Long)

  @Query("SELECT SUM(durationHours) FROM flight_logs WHERE userId = :userId")
  fun getTotalFlightHours(userId: Long): Flow<Double?>
}

@Dao
interface QuizRecordDao {
  @Query("SELECT * FROM quiz_records WHERE userId = :userId ORDER BY completedAt DESC")
  fun getQuizRecordsForUser(userId: Long): Flow<List<QuizRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuizRecord(record: QuizRecordEntity): Long

  @Query("SELECT AVG(percentage) FROM quiz_records WHERE userId = :userId")
  fun getAverageScore(userId: Long): Flow<Double?>
}
