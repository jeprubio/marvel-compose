package com.rumosoft.components.presentation.component

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable

@Composable
fun isExpandedDisplay(): Boolean =
    currentWindowWidthSizeClass() == WindowWidthSizeClass.Expanded

@Composable
fun isWindowCompact(): Boolean =
    currentWindowWidthSizeClass() == WindowWidthSizeClass.Compact

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
private fun currentWindowWidthSizeClass(): WindowWidthSizeClass {
    // No Activity in previews: fall back to the phone layout.
    val activity = LocalActivity.current ?: return WindowWidthSizeClass.Compact
    return calculateWindowSizeClass(activity).widthSizeClass
}
