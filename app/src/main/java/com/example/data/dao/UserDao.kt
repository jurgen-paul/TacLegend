package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.ActiveSessionEntity
import com.example.data.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  suspend fun getUserByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
  suspend fun getUserById(userId: Long): UserEntity?

  @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
  fun observeUserById(userId: Long): Flow<UserEntity?>

  @Query("SELECT * FROM users ORDER BY id ASC")
  fun getAllUsers(): Flow<List<UserEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertUser(user: UserEntity): Long

  @Update
  suspend fun updateUser(user: UserEntity)

  @Query("UPDATE users SET totalFlightHours = totalFlightHours + :additionalHours WHERE id = :userId")
  suspend fun addFlightHours(userId: Long, additionalHours: Double)

  @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
  fun observeActiveSession(): Flow<ActiveSessionEntity?>

  @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
  suspend fun getActiveSession(): ActiveSessionEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun setActiveSession(session: ActiveSessionEntity)

  @Query("DELETE FROM active_session")
  suspend fun clearSession()
}
