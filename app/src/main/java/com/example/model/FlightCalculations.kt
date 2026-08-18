package com.example.model

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object FlightCalculations {

  data class FlightLegResult(
    val windCorrectionAngleDeg: Double,
    val trueHeadingDeg: Double,
    val magneticHeadingDeg: Double,
    val groundSpeedKts: Double,
    val crosswindKts: Double,
    val headwindKts: Double,
    val estimatedTimeEnrouteMin: Double,
    val totalFuelBurnGal: Double
  )

  fun computeFlightLeg(
    trueAirspeedKts: Double,
    trueCourseDeg: Double,
    windDirectionDeg: Double,
    windSpeedKts: Double,
    magneticVariationDeg: Double, // positive for West, negative for East (or standard: East is least, West is best)
    distanceNm: Double,
    fuelFlowGph: Double
  ): FlightLegResult {
    if (trueAirspeedKts <= 0) {
      return FlightLegResult(0.0, trueCourseDeg, trueCourseDeg, 0.0, 0.0, 0.0, 0.0, 0.0)
    }

    val windAngleRad = Math.toRadians((windDirectionDeg - trueCourseDeg + 360) % 360)
    val crosswindComponent = windSpeedKts * sin(windAngleRad)
    val headwindComponent = windSpeedKts * cos(windAngleRad)

    val crossRatio = (crosswindComponent / trueAirspeedKts).coerceIn(-1.0, 1.0)
    val wcaRad = asin(crossRatio)
    val wcaDeg = Math.toDegrees(wcaRad)

    var trueHeading = (trueCourseDeg + wcaDeg + 360) % 360
    var magneticHeading = (trueHeading + magneticVariationDeg + 360) % 360

    val groundSpeed = (trueAirspeedKts * cos(wcaRad) - headwindComponent).coerceAtLeast(1.0)
    val timeHours = distanceNm / groundSpeed
    val timeMinutes = timeHours * 60.0
    val fuelBurn = timeHours * fuelFlowGph

    return FlightLegResult(
      windCorrectionAngleDeg = (wcaDeg * 10).roundToInt() / 10.0,
      trueHeadingDeg = (trueHeading * 10).roundToInt() / 10.0,
      magneticHeadingDeg = (magneticHeading * 10).roundToInt() / 10.0,
      groundSpeedKts = (groundSpeed * 10).roundToInt() / 10.0,
      crosswindKts = (abs(crosswindComponent) * 10).roundToInt() / 10.0,
      headwindKts = (headwindComponent * 10).roundToInt() / 10.0,
      estimatedTimeEnrouteMin = (timeMinutes * 10).roundToInt() / 10.0,
      totalFuelBurnGal = (fuelBurn * 10).roundToInt() / 10.0
    )
  }

  data class DensityAltitudeResult(
    val pressureAltitudeFt: Int,
    val densityAltitudeFt: Int,
    val isaStandardTempC: Double,
    val isaDeviationC: Double
  )

  fun computeDensityAltitude(
    fieldElevationFt: Double,
    altimeterInHg: Double,
    temperatureCelsius: Double
  ): DensityAltitudeResult {
    // Pressure altitude = Field elevation + (29.92 - Altimeter) * 1000
    val pressureAltitude = fieldElevationFt + (29.92 - altimeterInHg) * 1000.0
    val isaTemp = 15.0 - (1.98 * (fieldElevationFt / 1000.0))
    val isaDev = temperatureCelsius - isaTemp
    // Density Altitude = Pressure Altitude + (120 * (OAT - ISA))
    val densityAltitude = pressureAltitude + (120.0 * (temperatureCelsius - isaTemp))

    return DensityAltitudeResult(
      pressureAltitudeFt = pressureAltitude.roundToInt(),
      densityAltitudeFt = densityAltitude.roundToInt(),
      isaStandardTempC = (isaTemp * 10).roundToInt() / 10.0,
      isaDeviationC = (isaDev * 10).roundToInt() / 10.0
    )
  }
}
