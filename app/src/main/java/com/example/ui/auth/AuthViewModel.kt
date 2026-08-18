package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.entity.ActiveSessionEntity
import com.example.data.entity.UserEntity
import com.example.data.repository.TacRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState {
  object Idle : AuthUiState
  object Loading : AuthUiState
  data class Success(val user: UserEntity) : AuthUiState
  data class Error(val message: String) : AuthUiState
}

class AuthViewModel(private val repository: TacRepository) : ViewModel() {

  val activeSession: StateFlow<ActiveSessionEntity?> = repository.activeSession
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
  val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

  fun login(email: String, pass: String) {
    if (email.isBlank()) {
      _uiState.value = AuthUiState.Error("Please enter your aviator email or callsign.")
      return
    }
    viewModelScope.launch {
      _uiState.value = AuthUiState.Loading
      val result = repository.login(email, pass)
      result.onSuccess {
        _uiState.value = AuthUiState.Success(it)
      }.onFailure {
        _uiState.value = AuthUiState.Error(it.message ?: "Authentication failed.")
      }
    }
  }

  fun register(
    email: String,
    pass: String,
    displayName: String,
    callsign: String,
    rating: String,
    homeBase: String,
    aircraft: String
  ) {
    if (email.isBlank() || pass.isBlank()) {
      _uiState.value = AuthUiState.Error("Email and Password are required.")
      return
    }
    viewModelScope.launch {
      _uiState.value = AuthUiState.Loading
      val result = repository.register(
        email = email,
        password = pass,
        displayName = displayName,
        callsign = callsign,
        pilotRating = rating,
        homeBaseIcao = homeBase,
        activeAircraft = aircraft
      )
      result.onSuccess {
        _uiState.value = AuthUiState.Success(it)
      }.onFailure {
        _uiState.value = AuthUiState.Error(it.message ?: "Registration failed.")
      }
    }
  }

  fun loginAsGuest() {
    viewModelScope.launch {
      _uiState.value = AuthUiState.Loading
      val result = repository.loginAsGuest()
      result.onSuccess {
        _uiState.value = AuthUiState.Success(it)
      }.onFailure {
        _uiState.value = AuthUiState.Error(it.message ?: "Guest login failed.")
      }
    }
  }

  fun quickLoginDemo(email: String) {
    login(email, "pilot123")
  }

  fun clearError() {
    _uiState.value = AuthUiState.Idle
  }
}
