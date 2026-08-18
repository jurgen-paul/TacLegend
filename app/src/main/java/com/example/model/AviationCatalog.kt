package com.example.model

object AviationCatalog {

  val AIRSPACE_RULES = listOf(
    AirspaceRule(
      airspaceClass = "Class A",
      dimensions = "18,000' MSL up to FL600 across contiguous USA",
      entryRequirements = "ATC Clearance & IFR Flight Plan Required",
      pilotCertMinimum = "Instrument Rating Required",
      vfrVisibility = "VFR Flight Not Permitted",
      cloudClearance = "N/A (IFR Only)",
      transponderRequired = true
    ),
    AirspaceRule(
      airspaceClass = "Class B",
      dimensions = "Surface to 10,000' MSL (Custom multi-tier upside-down wedding cake)",
      entryRequirements = "Explicit ATC Clearance (\"Cleared to enter Class Bravo\")",
      pilotCertMinimum = "Private Pilot (or Student with endorsement)",
      vfrVisibility = "3 Statute Miles",
      cloudClearance = "Clear of Clouds",
      transponderRequired = true
    ),
    AirspaceRule(
      airspaceClass = "Class C",
      dimensions = "Surface to 4,000' AGL (Core 5nm radius SFC-4000, Shelf 10nm 1200-4000)",
      entryRequirements = "Two-way radio communication established (ATC states your callsign)",
      pilotCertMinimum = "Student Pilot",
      vfrVisibility = "3 Statute Miles",
      cloudClearance = "500' Below / 1,000' Above / 2,000' Horizontal (3-152)",
      transponderRequired = true
    ),
    AirspaceRule(
      airspaceClass = "Class D",
      dimensions = "Surface up to 2,500' AGL (Typically 4nm radius)",
      entryRequirements = "Two-way radio communication established",
      pilotCertMinimum = "Student Pilot",
      vfrVisibility = "3 Statute Miles",
      cloudClearance = "500' Below / 1,000' Above / 2,000' Horizontal (3-152)",
      transponderRequired = false
    ),
    AirspaceRule(
      airspaceClass = "Class E (Below 10,000' MSL)",
      dimensions = "Surface, 700' AGL, or 1,200' AGL up to 17,999' MSL",
      entryRequirements = "None for VFR",
      pilotCertMinimum = "Student Pilot",
      vfrVisibility = "3 Statute Miles",
      cloudClearance = "500' Below / 1,000' Above / 2,000' Horizontal (3-152)",
      transponderRequired = false
    ),
    AirspaceRule(
      airspaceClass = "Class E (At/Above 10,000' MSL)",
      dimensions = "10,000' MSL up to 17,999' MSL (excluding <= 2,500' AGL)",
      entryRequirements = "None for VFR (Transponder Mode C + ADS-B Out)",
      pilotCertMinimum = "Student Pilot",
      vfrVisibility = "5 Statute Miles",
      cloudClearance = "1,000' Below / 1,000' Above / 1 Statute Mile Horizontal (5-111)",
      transponderRequired = true
    ),
    AirspaceRule(
      airspaceClass = "Class G (Day <= 1,200' AGL)",
      dimensions = "Surface up to overlying Class E floor",
      entryRequirements = "None",
      pilotCertMinimum = "Student Pilot",
      vfrVisibility = "1 Statute Mile",
      cloudClearance = "Clear of Clouds",
      transponderRequired = false
    )
  )

  val SYMBOLS = listOf(
    // 1. Airspaces
    TacSymbol(
      id = "sym_class_b_tier",
      codeName = "Class B Airspace Boundary & Fraction (e.g. 100/SFC, 100/30)",
      category = TacCategory.AIRSPACE,
      renderType = SymbolRenderType.CLASS_B_CIRCLE,
      shortDescription = "Solid heavy blue lines depicting concentric Class B ceiling & floor in hundreds of feet MSL.",
      fullExplanation = "Terminal Area Charts (TAC) present ultra-detailed 1:250,000 scale boundaries of Class B airspace surrounding major airports. The fraction indicates the ceiling over the floor. For instance, '100/30' signifies the airspace extends from 3,000 feet MSL up to 10,000 feet MSL.",
      vfrMinimumsOrAltitudes = "3 SM Visibility, Clear of Clouds. Ceiling typically 10,000' MSL.",
      communicationRequirement = "Strict ATC clearance required prior to entry (\"Cleared into Class Bravo\"). Merely hearing your callsign is insufficient.",
      equipmentRequirement = "Two-way radio, 4096-code Transponder with Mode C, ADS-B Out (14 CFR 91.225).",
      faaReference = "AIM 3-2-3 / 14 CFR §91.131",
      keyPilotTip = "Always check the lateral shelf boundary numbers before descending or climbing to avoid airspace bust."
    ),
    TacSymbol(
      id = "sym_class_c_tier",
      codeName = "Class C Airspace Boundary (Solid Magenta Lines)",
      category = TacCategory.AIRSPACE,
      renderType = SymbolRenderType.CLASS_C_CIRCLE,
      shortDescription = "Solid magenta concentric circles depicting 5nm inner core and 10nm outer shelf.",
      fullExplanation = "Class C airspace surrounds busy regional airports with radar approach control. Consists of a surface area (SFC to 4,000' AGL) and an outer shelf (1,200' AGL to 4,000' AGL).",
      vfrMinimumsOrAltitudes = "3 SM Visibility, 500' below / 1,000' above / 2,000' horizontal from clouds.",
      communicationRequirement = "Two-way radio communication must be established (controller says your callsign).",
      equipmentRequirement = "Two-way radio, Mode C transponder, ADS-B Out.",
      faaReference = "AIM 3-2-4 / 14 CFR §91.130",
      keyPilotTip = "If ATC responds 'Aircraft calling standby', communication is NOT established. If ATC responds 'Cessna 172SP standby', communication IS established."
    ),
    TacSymbol(
      id = "sym_class_d_ring",
      codeName = "Class D Airspace Boundary (Segmented Blue Ring)",
      category = TacCategory.AIRSPACE,
      renderType = SymbolRenderType.CLASS_D_DASHED,
      shortDescription = "Dashed blue ring surrounding airports with an operational control tower.",
      fullExplanation = "Typically extends from surface up to 2,500' AGL. The ceiling is indicated inside a boxed number (e.g. [25] for 2,500' MSL, [-25] for up to but not including 2,500' MSL).",
      vfrMinimumsOrAltitudes = "3 SM Visibility, 500' below / 1,000' above / 2,000' horizontal from clouds.",
      communicationRequirement = "Two-way radio contact must be established prior to entering Class D surface area.",
      equipmentRequirement = "Two-way radio.",
      faaReference = "AIM 3-2-5 / 14 CFR §91.129",
      keyPilotTip = "Class D airspace reverts to Class E or G when the control tower closes for the night."
    ),
    TacSymbol(
      id = "sym_class_e_vignette",
      codeName = "Class E Transition Area (Magenta Vignette 700' AGL)",
      category = TacCategory.AIRSPACE,
      renderType = SymbolRenderType.CLASS_E_MAGENTA,
      shortDescription = "Faded magenta boundary shading indicating Class E floor begins at 700' AGL.",
      fullExplanation = "Outside the magenta vignette, Class E floor is 1,200' AGL (unless shaded blue for surface/other). Inside the magenta vignette, controlled airspace lowers to 700' AGL to protect instrument approaches.",
      vfrMinimumsOrAltitudes = "Below 10,000' MSL: 3 SM, 3-152 cloud clearance.",
      communicationRequirement = "No communication requirement for VFR flights.",
      equipmentRequirement = "Standard VFR equipment.",
      faaReference = "AIM 3-2-6",
      keyPilotTip = "Useful indicator that instrument approach paths exist near the airport."
    ),
    TacSymbol(
      id = "sym_prohibited_restricted",
      codeName = "Prohibited & Restricted Areas (P-### / R-###)",
      category = TacCategory.MILITARY_SPECIAL,
      renderType = SymbolRenderType.PROHIBITED_RESTRICTED,
      shortDescription = "Blue cross-hatched combed borders with identifying P- or R- numbers.",
      fullExplanation = "Prohibited areas (e.g., P-56 Washington DC) prohibit all flight operations. Restricted areas (e.g., R-6701) contain unusual, often invisible hazards like artillery firing, missiles, or aerial gunnery.",
      vfrMinimumsOrAltitudes = "Altitudes specified in TAC tab / legend margin (e.g. SFC to FL250).",
      communicationRequirement = "Flight allowed in Restricted areas ONLY with active clearance from Controlling Agency when 'Cold' (inactive).",
      equipmentRequirement = "Per ATC directive.",
      faaReference = "AIM 3-4-2 / 14 CFR §91.133",
      keyPilotTip = "Never enter a Prohibited Area. For Restricted Areas, contact FSS or ATC to check active hours."
    ),
    TacSymbol(
      id = "sym_moa",
      codeName = "Military Operations Area (MOA)",
      category = TacCategory.MILITARY_SPECIAL,
      renderType = SymbolRenderType.MOA_HAZARD,
      shortDescription = "Magenta cross-hatched combed borders with named MOA title.",
      fullExplanation = "MOAs separate non-hazardous military flight activities (aerobatics, high-speed intercepts, combat maneuvers) from IFR traffic. VFR pilots are permitted to fly through, but extreme caution is strongly advised.",
      vfrMinimumsOrAltitudes = "Defined floor and ceiling (e.g., 5,000' MSL to 17,999' MSL).",
      communicationRequirement = "Not mandatory for VFR, but highly advised to contact Controlling Agency for radar advisories.",
      equipmentRequirement = "Mode C transponder recommended.",
      faaReference = "AIM 3-4-5",
      keyPilotTip = "Request VFR Flight Following when transiting an active MOA for traffic alerts."
    ),

    // 2. NavAids
    TacSymbol(
      id = "sym_vor_compass",
      codeName = "VORTAC / VOR-DME with Compass Rose",
      category = TacCategory.NAVAIDS,
      renderType = SymbolRenderType.VOR_COMPASS_ROSE,
      shortDescription = "Hexagonal symbol with 3-tab extensions surrounded by a 360-degree magnetic compass rose.",
      fullExplanation = "VORTAC combines VHF Omnidirectional Range (VOR) azimuth tracking with military TACAN distance measuring (DME). The oriented compass rose allows visual pilots to plot exact magnetic radials.",
      vfrMinimumsOrAltitudes = "Line of sight reception depending on altitude.",
      communicationRequirement = "Monitor Morse code identification tone or automated voice broadcast.",
      equipmentRequirement = "VOR / DME receiver or approved RNAV GPS.",
      faaReference = "AIM 1-1-3",
      keyPilotTip = "The 000° radial on the compass rose points to Magnetic North, matching your aircraft heading indicator."
    ),
    TacSymbol(
      id = "sym_ndb",
      codeName = "Non-Directional Beacon (NDB)",
      category = TacCategory.NAVAIDS,
      renderType = SymbolRenderType.NDB_SYMBOL,
      shortDescription = "Dot-matrix pattern surrounded by concentric magenta circles.",
      fullExplanation = "Low/medium frequency radio station transmitting non-directional signals tracked by Automatic Direction Finder (ADF) instruments.",
      vfrMinimumsOrAltitudes = "Subject to night effect and electrical storm interference.",
      communicationRequirement = "Continuous 3-letter Morse code broadcast.",
      equipmentRequirement = "ADF Receiver.",
      faaReference = "AIM 1-1-2",
      keyPilotTip = "Needle on ADF points directly TO the station regardless of aircraft heading."
    ),
    TacSymbol(
      id = "sym_rnav_fix",
      codeName = "RNAV GPS Waypoint (Four-Point Star)",
      category = TacCategory.NAVAIDS,
      renderType = SymbolRenderType.RNAV_WAYPOINT,
      shortDescription = "Small magenta four-point star with 5-letter pronounceable name.",
      fullExplanation = "Pre-defined geographical coordinates used for GPS RNAV area navigation routes, Terminal arrivals (STAR), and Departures (SID).",
      vfrMinimumsOrAltitudes = "Defined at specific waypoint crossing altitudes.",
      communicationRequirement = "Standard ATC route clearances.",
      equipmentRequirement = "IFR/VFR certified GNSS GPS.",
      faaReference = "AIM 1-1-17",
      keyPilotTip = "Fly-by waypoints allow anticipation turns; Fly-over waypoints require overflight before turning."
    ),

    // 3. Airports
    TacSymbol(
      id = "sym_hard_runway_airport",
      codeName = "Civil Hard-Surfaced Airport (Blue/Magenta)",
      category = TacCategory.AIRPORTS,
      renderType = SymbolRenderType.AIRPORT_HARD_SURFACE,
      shortDescription = "Circular outline enclosing runway diagrams (Blue = Control Tower, Magenta = Non-Towered).",
      fullExplanation = "Hard-surfaced runways at least 1,500' in length. Runways exceeding 8,069' are depicted to exact scale without the enclosing circle. Towered airports are colored Blue; non-towered airports are colored Magenta.",
      vfrMinimumsOrAltitudes = "Pattern altitude typically 1,000' AGL (check chart data block).",
      communicationRequirement = "CTAF / Tower frequency listed in data block (e.g. CT - 119.9 *C).",
      equipmentRequirement = "Standard aircraft equipment; radio required for Class B/C/D.",
      faaReference = "Chart User's Guide (Aero Charts)",
      keyPilotTip = "The star symbol above the airport circle indicates an operational rotating beacon from dusk to dawn."
    ),
    TacSymbol(
      id = "sym_military_airport",
      codeName = "Military Airfield / Naval Air Station",
      category = TacCategory.AIRPORTS,
      renderType = SymbolRenderType.AIRPORT_MILITARY,
      shortDescription = "Double-ringed circle with scaled runway layouts and military designators.",
      fullExplanation = "Airfield operated exclusively or primarily by military branches (USAF, USN, USMC, Army). Civilian use requires prior permission (PPR) except in emergencies.",
      vfrMinimumsOrAltitudes = "Military overhead break patterns operate at 1,500' to 2,000' AGL at high speed.",
      communicationRequirement = "Military Tower / Ground frequencies.",
      equipmentRequirement = "Military PPR or emergency declaration.",
      faaReference = "DoD FLIP / FAA Chart Guide",
      keyPilotTip = "Military rotating beacons flash White-White-Green (two quick white flashes, one green)."
    ),
    TacSymbol(
      id = "sym_heliport",
      codeName = "Heliport (Circled 'H')",
      category = TacCategory.AIRPORTS,
      renderType = SymbolRenderType.HELIPORT,
      shortDescription = "Magenta or blue circle containing bold capital letter 'H'.",
      fullExplanation = "Designated landing pad or rooftop heliport for rotorcraft operations, hospital medevac, and VIP transport.",
      vfrMinimumsOrAltitudes = "Helicopter traffic patterns operate at 500' AGL.",
      communicationRequirement = "Helicopter CTAF or UNICOM frequency.",
      equipmentRequirement = "VFR Helicopter equipment.",
      faaReference = "AIM 10-1-1",
      keyPilotTip = "Hospital heliports often have high emergency helicopter traffic with priority right-of-way."
    ),

    // 4. Obstacles
    TacSymbol(
      id = "sym_tower_unlighted",
      codeName = "Obstruction Below 1,000' AGL (Unlighted/Lighted)",
      category = TacCategory.OBSTACLES,
      renderType = SymbolRenderType.OBSTACLE_TOWER_UNLIGHTED,
      shortDescription = "Inverted 'V' or spire with top MSL elevation and bracketed AGL height.",
      fullExplanation = "Man-made tower, chimney, or structure extending at least 200' AGL. The bold number above is elevation in feet Above Mean Sea Level (MSL); bracketed number below is height Above Ground Level (AGL).",
      vfrMinimumsOrAltitudes = "FAA 14 CFR 91.119 minimum safe altitude: 500' to 1,000' clearance.",
      communicationRequirement = "None.",
      equipmentRequirement = "Visual scanning and terrain awareness (TAWS).",
      faaReference = "14 CFR §91.119",
      keyPilotTip = "Guy wires extending from radio masts can reach hundreds of feet laterally and are virtually invisible from the cockpit."
    ),
    TacSymbol(
      id = "sym_tower_high_lighted",
      codeName = "High Obstruction 1,000' AGL or Higher (Lighted)",
      category = TacCategory.OBSTACLES,
      renderType = SymbolRenderType.OBSTACLE_TOWER_LIGHTED,
      shortDescription = "Large bold inverted 'V' with radiant lightning flash rays at the apex.",
      fullExplanation = "Towers exceeding 1,000' AGL are drawn with prominent extended legs and apex strobes to warn pilots of massive vertical hazards.",
      vfrMinimumsOrAltitudes = "Give at least 2,000' lateral clearance in reduced visibility.",
      communicationRequirement = "NOTAMs broadcast if lighting is reported inoperative.",
      equipmentRequirement = "Visual / TAWS.",
      faaReference = "AC 70/7460-1",
      keyPilotTip = "High towers frequently penetrate low cloud bases during marginal VFR."
    ),
    TacSymbol(
      id = "sym_wind_farm",
      codeName = "Wind Turbine Farm Cluster",
      category = TacCategory.OBSTACLES,
      renderType = SymbolRenderType.WIND_TURBINE_FARM,
      shortDescription = "Cluster of three-bladed pinwheel symbols enclosed in dashed boundary.",
      fullExplanation = "Multiple rotating wind turbine generators typically 300' to 600' AGL. Blades produce wake vortices and can create radar clutter on air traffic displays.",
      vfrMinimumsOrAltitudes = "Maintain minimum 1,000' above tallest turbine in the farm.",
      communicationRequirement = "None.",
      equipmentRequirement = "Visual lookout.",
      faaReference = "FAA Aeronautical Chart User's Guide",
      keyPilotTip = "Rotating turbine tips can travel at over 180 mph and cause severe turbulence."
    ),
    TacSymbol(
      id = "sym_mef",
      codeName = "Maximum Elevation Figure (MEF)",
      category = TacCategory.OBSTACLES,
      renderType = SymbolRenderType.MEF_NUMBER,
      shortDescription = "Large bold number for thousands of feet and smaller superscript for hundreds.",
      fullExplanation = "Calculated per bounded quadrangle (latitude/longitude degree). Represents the highest known feature (natural terrain or obstacle) plus a buffer of 100 to 300 feet, rounded up to next 100 feet.",
      vfrMinimumsOrAltitudes = "e.g. 4^6 means 4,600' MSL is the maximum elevation figure in that grid box.",
      communicationRequirement = "None.",
      equipmentRequirement = "Altimeter correctly set to local station pressure.",
      faaReference = "AIM 3-5-2",
      keyPilotTip = "Flying at or above the MEF guarantees obstacle clearance across the entire quadrangle."
    ),

    // 5. VFR Flyways
    TacSymbol(
      id = "sym_vfr_flyway",
      codeName = "VFR Flyway Planning Arrow & Altitude Box",
      category = TacCategory.VFR_FLYWAY,
      renderType = SymbolRenderType.VFR_FLYWAY_ARROW,
      shortDescription = "Thick shaded teal arrows on back of TAC chart with recommended cruising altitudes.",
      fullExplanation = "VFR Flyways are flight paths designed on Terminal Area Charts to assist VFR pilots in bypassing or transitioning heavy Class B terminal traffic without entering Class B airspace and without requiring ATC clearance.",
      vfrMinimumsOrAltitudes = "Altitudes specified inside boxes (e.g. 4,500' EAST / 3,500' WEST).",
      communicationRequirement = "ATC clearance NOT required, but monitoring Approach frequency is strongly recommended.",
      equipmentRequirement = "Two-way radio, transponder.",
      faaReference = "AIM 3-5-5",
      keyPilotTip = "Adhering to recommended flyway altitudes keeps you below heavy commercial jet descent corridors."
    ),
    TacSymbol(
      id = "sym_vfr_checkpoint",
      codeName = "Visual Checkpoint / Reporting Point (Magenta Flag)",
      category = TacCategory.VFR_FLYWAY,
      renderType = SymbolRenderType.VFR_CHECKPOINT_FLAG,
      shortDescription = "Small magenta pennant flag marking prominent geographic landmark.",
      fullExplanation = "Prominent visual landmarks (stadiums, dams, bridges, racetrack, interstate junctions) used by pilots and air traffic controllers to establish position reports.",
      vfrMinimumsOrAltitudes = "VFR weather minimums.",
      communicationRequirement = "Report landmark name to ATC (e.g. 'Seattle Tower, Cessna 172 over Boeing Field Flag').",
      equipmentRequirement = "Visual navigation.",
      faaReference = "AIM 4-2-1",
      keyPilotTip = "Keep eyes outside—visual checkpoints attract high concentrations of VFR traffic."
    )
  )

  // Quiz Questions for Mastery Drills
  val QUIZ_QUESTIONS = listOf(
    QuizQuestion(
      id = 1,
      category = "Airspace & Rules",
      prompt = "What is the mandatory pilot action before entering Class B airspace under VFR?",
      options = listOf(
        "Establish two-way radio communication with your callsign acknowledged",
        "Receive explicit ATC clearance stating 'Cleared to enter Class Bravo'",
        "Squawk 1200 on transponder and monitor tower frequency",
        "File an IFR flight plan 30 minutes in advance"
      ),
      correctIndex = 1,
      explanation = "14 CFR §91.131 requires explicit clearance. Even if ATC acknowledges your callsign, you CANNOT enter Class B until the controller explicitly states 'Cleared into Class Bravo'."
    ),
    QuizQuestion(
      id = 2,
      category = "Chart Symbology",
      prompt = "On a Terminal Area Chart, what does the fraction '100/30' within a Class B sector denote?",
      options = listOf(
        "Ceiling is 10,000' MSL and floor is 3,000' MSL",
        "Ceiling is 1,000' AGL and floor is 300' AGL",
        "Runway length is 10,000 feet with 30-degree magnetic heading",
        "Speed limit is 100 knots at 3,000 feet altitude"
      ),
      correctIndex = 0,
      explanation = "Airspace altitudes on TAC charts are shown in hundreds of feet MSL. '100/30' means ceiling 10,000' MSL and floor 3,000' MSL."
    ),
    QuizQuestion(
      id = 3,
      category = "NavAids & Instruments",
      prompt = "What does the 000-degree radial of a VOR compass rose on a sectional chart indicate?",
      options = listOf(
        "True North",
        "Magnetic North at the VOR station",
        "Grid North",
        "Runway heading of the nearest airport"
      ),
      correctIndex = 1,
      explanation = "VOR stations are aligned with Magnetic North during installation. The 000° radial points directly along magnetic north at the station."
    ),
    QuizQuestion(
      id = 4,
      category = "Obstacles & Hazards",
      prompt = "When reading tower obstacle data '1549 (420)', what does the bracketed (420) represent?",
      options = listOf(
        "Radio beacon transmitting frequency 420 kHz",
        "Height of the obstruction Above Ground Level (AGL)",
        "Elevation above sea level in meters",
        "Distance in feet from the nearest runway threshold"
      ),
      correctIndex = 1,
      explanation = "The top bold number is elevation Above Mean Sea Level (MSL: 1,549 ft), while the bracketed number is the physical tower height Above Ground Level (AGL: 420 ft)."
    ),
    QuizQuestion(
      id = 5,
      category = "VFR Minimums",
      prompt = "What are the basic VFR cloud clearance requirements in Class C and Class D airspace?",
      options = listOf(
        "Clear of clouds with 1 statute mile visibility",
        "500' below, 1,000' above, and 2,000' horizontal with 3 statute miles visibility",
        "1,000' below, 1,000' above, and 1 mile horizontal with 5 statute miles visibility",
        "2,000' below, 2,000' above, and 3 miles horizontal"
      ),
      correctIndex = 1,
      explanation = "Class C and D standard VFR minimum is 3 statute miles visibility with the 3-152 rule: 500 ft below, 1,000 ft above, and 2,000 ft horizontal cloud separation."
    ),
    QuizQuestion(
      id = 6,
      category = "Emergency & Transponder",
      prompt = "What standard transponder squawk code is used by pilots to signal two-way radio failure (lost comms)?",
      options = listOf(
        "Squawk 7500",
        "Squawk 7600",
        "Squawk 7700",
        "Squawk 1200"
      ),
      correctIndex = 1,
      explanation = "Squawk 7600 is Lost Communications (7500 is Hijacking, 7700 is In-flight Emergency, 1200 is Standard VFR)."
    )
  )
}

data class QuizQuestion(
  val id: Int,
  val category: String,
  val prompt: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)
