package com.example.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.entity.ActiveSessionEntity
import com.example.data.entity.FlightLogEntity
import com.example.data.entity.QuizRecordEntity
import com.example.data.entity.SavedWaypointEntity
import com.example.data.entity.UserEntity
import com.example.data.repository.TacRepository
import com.example.model.TacSymbol
import com.example.ui.components.ChartPoi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: TacRepository) : ViewModel() {

  val activeSession: StateFlow<ActiveSessionEntity?> = repository.activeSession
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val currentUser: StateFlow<UserEntity?> = activeSession.flatMapLatest { session ->
    if (session != null) repository.observeUser(session.userId) else flowOf(null)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _selectedTab = MutableStateFlow(0)
  val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

  private val _nightMode = MutableStateFlow(true)
  val nightMode: StateFlow<Boolean> = _nightMode.asStateFlow()

  // Reactive flow of waypoints for active user
  val savedWaypoints: StateFlow<List<SavedWaypointEntity>> = currentUser.flatMapLatest { user ->
    if (user != null) repository.getWaypoints(user.id) else flowOf(emptyList())
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Reactive flow of flight logs for active user
  val flightLogs: StateFlow<List<FlightLogEntity>> = currentUser.flatMapLatest { user ->
    if (user != null) repository.getFlightLogs(user.id) else flowOf(emptyList())
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Reactive flow of quiz records for active user
  val quizRecords: StateFlow<List<QuizRecordEntity>> = currentUser.flatMapLatest { user ->
    if (user != null) repository.getQuizRecords(user.id) else flowOf(emptyList())
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Total flight hours computed
  val totalFlightHours: StateFlow<Double> = flightLogs.combine(currentUser) { logs, user ->
    logs.sumOf { it.durationHours } + (user?.totalFlightHours ?: 0.0)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

  fun selectTab(index: Int) {
    _selectedTab.value = index
  }

  fun toggleNightMode() {
    _nightMode.value = !_nightMode.value
  }

  fun switchUser(userId: Long) {
    viewModelScope.launch {
      repository.switchUser(userId)
    }
  }

  fun logout() {
    viewModelScope.launch {
      repository.logout()
    }
  }

  fun saveSymbolAsWaypoint(symbol: TacSymbol) {
    viewModelScope.launch {
      val userId = currentUser.value?.id ?: 1
      val wp = SavedWaypointEntity(
        userId = userId,
        name = symbol.codeName,
        identifier = symbol.id.uppercase(),
        type = symbol.category.displayName,
        frequency = symbol.communicationRequirement.take(30),
        notes = "${symbol.shortDescription}. ${symbol.keyPilotTip}"
      )
      repository.saveWaypoint(wp)
    }
  }

  fun savePoiAsWaypoint(poi: ChartPoi) {
    viewModelScope.launch {
      val userId = currentUser.value?.id ?: 1
      val wp = SavedWaypointEntity(
        userId = userId,
        name = poi.name,
        identifier = poi.code,
        type = poi.type,
        frequency = poi.frequency,
        notes = "${poi.altitudeInfo}. ${poi.notes}"
      )
      repository.saveWaypoint(wp)
    }
  }

  fun addFlightLog(log: FlightLogEntity) {
    viewModelScope.launch {
      val userId = currentUser.value?.id ?: 1
      repository.addFlightLog(log.copy(userId = userId))
    }
  }

  fun deleteFlightLog(logId: Long) {
    viewModelScope.launch {
      val userId = currentUser.value?.id ?: 1
      repository.deleteFlightLog(logId, userId)
    }
  }

  fun addCustomWaypoint(wp: SavedWaypointEntity) {
    viewModelScope.launch {
      val userId = currentUser.value?.id ?: 1
      repository.saveWaypoint(wp.copy(userId = userId))
    }
  }

  fun deleteWaypoint(waypointId: Long) {
    viewModelScope.launch {
      val userId = currentUser.value?.id ?: 1
      repository.deleteWaypoint(waypointId, userId)
    }
  }

  fun recordQuizResult(category: String, score: Int, total: Int) {
    viewModelScope.launch {
      val userId = currentUser.value?.id ?: 1
      val percentage = if (total > 0) (score * 100) / total else 0
      val passed = percentage >= 80
      val record = QuizRecordEntity(
        userId = userId,
        category = category,
        score = score,
        totalQuestions = total,
        percentage = percentage,
        passed = passed,
        completedAt = System.currentTimeMillis()
      )
      repository.recordQuizResult(record)
    }
  }

  fun updateProfile(updated: UserEntity) {
    viewModelScope.launch {
      repository.updateUserProfile(updated)
    }
  }
}
