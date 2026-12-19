package com.rumosoft.marvelcompose.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.launchActivity
import com.rumosoft.marvelcompose.presentation.navigation.NAVIGATION_HOST_TEST_TAG

fun CharactersScreenTest.charactersScreenRobot(func: CharactersScreenRobot.() -> Unit) =
    CharactersScreenRobot(composeTestRule).apply { func() }

class CharactersScreenRobot(private val composeTestRule: ComposeContentTestRule) {

    init {
        launchActivity<MainActivity>()
    }

    @OptIn(ExperimentalTestApi::class)
    fun scrollBottom() {
        composeTestRule.waitUntilExactlyOneExists(hasText("character 1"))
        composeTestRule.onNodeWithTag(NAVIGATION_HOST_TEST_TAG).performTouchInput { swipeUp() }
    }

    @OptIn(ExperimentalTestApi::class)
    fun clickOnCharacter(characterName: String) {
        composeTestRule.waitUntilExactlyOneExists(hasText("character 1"))
        composeTestRule.onNodeWithText(characterName).performClick()
    }

    infix fun verify(func: CharactersScreenResult.() -> Unit) =
        CharactersScreenResult(composeTestRule).apply { func() }
}

class CharactersScreenResult(
    private val composeTestRule: ComposeContentTestRule,
) {
    fun charactersAreDisplayed() {
        textIsDisplayed("Characters")
    }

    fun characterIsDisplayed(characterName: String) {
        textIsDisplayed(characterName)
    }

    @OptIn(ExperimentalTestApi::class)
    fun moreCharactersLoaded() {
        // Page 2 items (21..40) are lazily composed, so they may exist off-screen:
        // assert they are part of the tree rather than visible.
        composeTestRule.waitUntilAtLeastOneExists(
            SemanticsMatcher("text is a character from page 2 (21..40)") { node ->
                node.config.getOrNull(SemanticsProperties.Text)
                    ?.any { it.text.matches(Regex("character (2[1-9]|3\\d|40)")) } == true
            },
            timeoutMillis = 5_000,
        )
    }

    fun characterDetailsAreDisplayed(characterName: String) {
        textIsDisplayed(characterName)
        textIsDisplayed("Description")
        textIsDisplayed("Comics")
    }

    @OptIn(ExperimentalTestApi::class)
    fun textIsDisplayed(text: String) {
        composeTestRule.waitUntilExactlyOneExists(hasText(text))
        composeTestRule.onNodeWithText(text).assertIsDisplayed()
    }
}
