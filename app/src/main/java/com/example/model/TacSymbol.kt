package com.example.model

enum class TacCategory(val displayName: String, val badgeColorHex: Long) {
  AIRSPACE("Airspace Classes & Tiers", 0xFF1D4ED8),
  AIRPORTS("Airports & Runways", 0xFF10B981),
  NAVAIDS("NavAids & Radials", 0xFF6366F1),
  OBSTACLES("Obstacles & Hazards", 0xFFF59E0B),
  VFR_FLYWAY("VFR Flyways & Corridors", 0xFF00F5D4),
  MILITARY_SPECIAL("Military & Special Use", 0xFFDC2626),
  WEATHER_SYMBOLS("METAR / TAF & Weather", 0xFF38BDF8)
}

enum class SymbolRenderType {
  CLASS_B_CIRCLE,
  CLASS_C_CIRCLE,
  CLASS_D_DASHED,
  CLASS_E_MAGENTA,
  PROHIBITED_RESTRICTED,
  MOA_HAZARD,
  VOR_COMPASS_ROSE,
  VORTAC_SYMBOL,
  NDB_SYMBOL,
  RNAV_WAYPOINT,
  AIRPORT_HARD_SURFACE,
  AIRPORT_MILITARY,
  AIRPORT_SEAPLANE,
  HELIPORT,
  OBSTACLE_TOWER_UNLIGHTED,
  OBSTACLE_TOWER_LIGHTED,
  OBSTACLE_GROUP,
  WIND_TURBINE_FARM,
  POWER_TRANSMISSION_LINE,
  VFR_FLYWAY_ARROW,
  VFR_CHECKPOINT_FLAG,
  MEF_NUMBER,
  PARACHUTE_AREA,
  ISOGONIC_LINE
}

data class TacSymbol(
  val id: String,
  val codeName: String,
  val category: TacCategory,
  val renderType: SymbolRenderType,
  val shortDescription: String,
  val fullExplanation: String,
  val vfrMinimumsOrAltitudes: String,
  val communicationRequirement: String,
  val equipmentRequirement: String,
  val faaReference: String,
  val keyPilotTip: String
)

data class AirspaceRule(
  val airspaceClass: String,
  val dimensions: String,
  val entryRequirements: String,
  val pilotCertMinimum: String,
  val vfrVisibility: String,
  val cloudClearance: String,
  val transponderRequired: Boolean
)
