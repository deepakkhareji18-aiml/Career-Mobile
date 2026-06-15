package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.JobMatch
import com.example.ui.screens.JobCardItem
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val job = JobMatch(
      id = 1,
      title = "AI Solutions Engineer",
      company = "Nebula Systems Ltd.",
      type = "Remote / WFH",
      description = "Build secure, production-grade applications leveraging Large Language Models and hybrid clouds.",
      skillsRequired = "Python, Kotlin, Retrofit, Gemini API",
      matchingScore = 98,
      howToApply = "Prepare a portfolio demonstrating clean code and API connectivity.",
      isBookmarked = true
    )
    composeTestRule.setContent { 
      MyApplicationTheme { 
        JobCardItem(
          job = job,
          isExpanded = true,
          onToggleExpand = {},
          onToggleBookmark = {}
        )
      } 
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
