package com.rumosoft.components.presentation.component

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel5)
internal class WindowSizeKtTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun window_size_helpers_update_when_size_class_changes() {
        // Same pixel width, lower density: about 393dp (Compact) becomes 1080dp (Expanded).
        var density by mutableStateOf(2.75f)
        var isExpanded = false
        var isCompact = false
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density)) {
                isExpanded = isExpandedDisplay()
                isCompact = isWindowCompact()
            }
        }
        composeTestRule.waitForIdle()
        assertFalse(isExpanded)
        assertTrue(isCompact)

        density = 1f
        composeTestRule.waitForIdle()

        assertTrue(isExpanded)
        assertFalse(isCompact)
    }
}
