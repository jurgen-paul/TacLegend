package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.FlightCalculations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("TacLegend", appName)
  }

  @Test
  fun `verify e6b wind calculation`() {
    val result = FlightCalculations.computeFlightLeg(
      trueAirspeedKts = 120.0,
      trueCourseDeg = 360.0,
      windDirectionDeg = 090.0,
      windSpeedKts = 20.0,
      magneticVariationDeg = 0.0,
      distanceNm = 60.0,
      fuelFlowGph = 10.0
    )
    assertTrue(result.groundSpeedKts > 110.0)
    assertEquals(20.0, result.crosswindKts, 0.5)
  }
}
