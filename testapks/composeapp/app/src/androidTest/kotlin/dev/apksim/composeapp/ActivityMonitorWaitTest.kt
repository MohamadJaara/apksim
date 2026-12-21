package dev.apksim.composeapp

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumentation.waitForMonitor from a test body: on a device the body waits on the instrumentation thread while the
 * main thread starts the activity. An activity the app starts comes up with `--start-activities -e startActivities
 * true` (apksim's option; the argument tells the test), and it comes up in a message of its own, as on a device.
 */
@RunWith(AndroidJUnit4::class)
class ActivityMonitorWaitTest {
  private val instrumentation = InstrumentationRegistry.getInstrumentation()

  /** An activity the test launches itself is already there: the wait returns it at once. */
  @Test
  fun aMonitorSeesAnActivityTheTestLaunches() {
    val monitor = instrumentation.addMonitor(SecondActivity::class.java.name, null, false)
    ActivityScenario.launch(SecondActivity::class.java).use {
      assertTrue(instrumentation.waitForMonitorWithTimeout(monitor, 5_000) is SecondActivity)
    }
  }

  @Test
  fun waitForMonitorSeesAnActivityTheAppStarts() {
    assumeTrue(InstrumentationRegistry.getArguments().getString("startActivities") == "true")
    val monitor = instrumentation.addMonitor(SecondActivity::class.java.name, null, false)
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      scenario.onActivity { it.startActivity(Intent(it, SecondActivity::class.java)) }
      val second = instrumentation.waitForMonitorWithTimeout(monitor, 5_000)
      assertTrue("$second", second is SecondActivity)
      instrumentation.runOnMainSync { second.finish() }
    }
  }

  @Test
  fun waitForMonitorWithoutTimeoutToo() {
    assumeTrue(InstrumentationRegistry.getArguments().getString("startActivities") == "true")
    val monitor = instrumentation.addMonitor(SecondActivity::class.java.name, null, false)
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      scenario.onActivity { it.startActivity(Intent(it, SecondActivity::class.java)) }
      val second = instrumentation.waitForMonitor(monitor)
      assertTrue("$second", second is SecondActivity)
      instrumentation.runOnMainSync { second.finish() }
    }
  }
}
