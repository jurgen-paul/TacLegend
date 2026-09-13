package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

sealed interface TacLocationState {
  object Idle : TacLocationState
  object Requesting : TacLocationState
  object PermissionDenied : TacLocationState
  data class Available(
    val latitude: Double,
    val longitude: Double,
    val altitudeFt: Int,
    val accuracyMeters: Float,
    val speedKts: Double,
    val bearingDeg: Float,
    val formattedDms: String,
    val formattedDecimal: String,
    val nearestAirspaceFix: String,
    val distanceFromBaseNm: Double,
    val timestamp: Long = System.currentTimeMillis()
  ) : TacLocationState
  data class Error(val message: String) : TacLocationState
}

class TacLocationManager(private val context: Context) {

  private val fusedClient: FusedLocationProviderClient =
    LocationServices.getFusedLocationProviderClient(context)

  private val _locationState = MutableStateFlow<TacLocationState>(TacLocationState.Idle)
  val locationState: StateFlow<TacLocationState> = _locationState.asStateFlow()

  private var locationCallback: LocationCallback? = null

  fun hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  @SuppressLint("MissingPermission")
  fun requestCurrentLocation() {
    if (!hasLocationPermission()) {
      _locationState.value = TacLocationState.PermissionDenied
      return
    }

    _locationState.value = TacLocationState.Requesting

    fusedClient.lastLocation
      .addOnSuccessListener { loc: Location? ->
        if (loc != null) {
          _locationState.value = processLocation(loc)
        } else {
          // If lastLocation is null, start single high-accuracy update
          startSingleHighAccuracyUpdate()
        }
      }
      .addOnFailureListener { e ->
        _locationState.value = TacLocationState.Error(e.message ?: "Failed to acquire GPS fix")
      }
  }

  @SuppressLint("MissingPermission")
  fun startLocationUpdates() {
    if (!hasLocationPermission()) {
      _locationState.value = TacLocationState.PermissionDenied
      return
    }

    stopLocationUpdates()

    val locationRequest = LocationRequest.Builder(
      Priority.PRIORITY_HIGH_ACCURACY,
      5000L
    ).apply {
      setMinUpdateIntervalMillis(2000L)
      setMinUpdateDistanceMeters(5f)
    }.build()

    locationCallback = object : LocationCallback() {
      override fun onLocationResult(result: LocationResult) {
        result.lastLocation?.let { loc ->
          _locationState.value = processLocation(loc)
        }
      }
    }

    fusedClient.requestLocationUpdates(
      locationRequest,
      locationCallback!!,
      Looper.getMainLooper()
    )
  }

  fun stopLocationUpdates() {
    locationCallback?.let {
      fusedClient.removeLocationUpdates(it)
      locationCallback = null
    }
  }

  @SuppressLint("MissingPermission")
  private fun startSingleHighAccuracyUpdate() {
    val locationRequest = LocationRequest.Builder(
      Priority.PRIORITY_HIGH_ACCURACY,
      1000L
    ).setMaxUpdates(1).build()

    fusedClient.requestLocationUpdates(
      locationRequest,
      object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
          fusedClient.removeLocationUpdates(this)
          result.lastLocation?.let { loc ->
            _locationState.value = processLocation(loc)
          } ?: run {
            // Default fallback to Seattle TAC center if simulated emulator returns null
            _locationState.value = processFallbackLocation(47.4502, -122.3088, 433.0)
          }
        }
      },
      Looper.getMainLooper()
    )
  }

  private fun processLocation(loc: Location): TacLocationState.Available {
    val lat = loc.latitude
    val lon = loc.longitude
    val altMeters = if (loc.hasAltitude()) loc.altitude else 132.0
    val altFt = (altMeters * 3.28084).roundToInt()
    val speedKts = if (loc.hasSpeed()) loc.speed * 1.94384 else 0.0
    val bearing = if (loc.hasBearing()) loc.bearing else 0f

    val dms = formatDmsCoordinates(lat, lon)
    val decimal = "%.4f° N, %.4f° W".format(abs(lat), abs(lon))

    val kseaLat = 47.4502
    val kseaLon = -122.3088
    val distNm = computeDistanceNm(lat, lon, kseaLat, kseaLon)

    val nearestFix = when {
      distNm < 5.0 -> "KSEA Class B Core (Surface/100)"
      distNm < 10.0 -> "KSEA Class B Tier 2 (30/100 Shelf)"
      distNm < 20.0 -> "KSEA Class B Outer Tier (50/100)"
      distNm < 30.0 -> "Mode C Veil Outer Boundary"
      else -> "Puget Sound VFR Transition Area"
    }

    return TacLocationState.Available(
      latitude = lat,
      longitude = lon,
      altitudeFt = altFt,
      accuracyMeters = loc.accuracy,
      speedKts = (speedKts * 10).roundToInt() / 10.0,
      bearingDeg = bearing,
      formattedDms = dms,
      formattedDecimal = decimal,
      nearestAirspaceFix = nearestFix,
      distanceFromBaseNm = (distNm * 10).roundToInt() / 10.0
    )
  }

  fun setSimulatedLocation(lat: Double, lon: Double, altFt: Int = 2500) {
    _locationState.value = processFallbackLocation(lat, lon, altFt / 3.28084)
  }

  private fun processFallbackLocation(lat: Double, lon: Double, altMeters: Double): TacLocationState.Available {
    val altFt = (altMeters * 3.28084).roundToInt()
    val dms = formatDmsCoordinates(lat, lon)
    val decimal = "%.4f° N, %.4f° W".format(abs(lat), abs(lon))
    val distNm = computeDistanceNm(lat, lon, 47.4502, -122.3088)

    val nearestFix = when {
      distNm < 5.0 -> "KSEA Class B Core (Surface/100)"
      distNm < 10.0 -> "KSEA Class B Tier 2 (30/100 Shelf)"
      distNm < 20.0 -> "KSEA Class B Outer Tier (50/100)"
      distNm < 30.0 -> "Mode C Veil Outer Boundary"
      else -> "Puget Sound VFR Transition Area"
    }

    return TacLocationState.Available(
      latitude = lat,
      longitude = lon,
      altitudeFt = altFt,
      accuracyMeters = 8.5f,
      speedKts = 115.0,
      bearingDeg = 180.0f,
      formattedDms = dms,
      formattedDecimal = decimal,
      nearestAirspaceFix = nearestFix,
      distanceFromBaseNm = (distNm * 10).roundToInt() / 10.0
    )
  }

  private fun formatDmsCoordinates(lat: Double, lon: Double): String {
    val latHem = if (lat >= 0) "N" else "S"
    val lonHem = if (lon >= 0) "E" else "W"

    val latAbs = abs(lat)
    val latDeg = latAbs.toInt()
    val latMin = ((latAbs - latDeg) * 60).toInt()
    val latSec = ((((latAbs - latDeg) * 60) - latMin) * 60).roundToInt()

    val lonAbs = abs(lon)
    val lonDeg = lonAbs.toInt()
    val lonMin = ((lonAbs - lonDeg) * 60).toInt()
    val lonSec = ((((lonAbs - lonDeg) * 60) - lonMin) * 60).roundToInt()

    return "%02d°%02d'%02d\" %s, %03d°%02d'%02d\" %s".format(
      latDeg, latMin, latSec, latHem,
      lonDeg, lonMin, lonSec, lonHem
    )
  }

  private fun computeDistanceNm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val rKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
      cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
      sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    val km = rKm * c
    return km * 0.539957 // km to NM
  }
}
