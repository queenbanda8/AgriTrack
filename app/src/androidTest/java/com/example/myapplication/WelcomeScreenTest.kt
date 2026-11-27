package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.screens.WelcomeScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test

class WelcomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testWelcomeScreenRendersBenefitsAndButtons() {
        val viewModel = AgriTrackViewModel()
        composeTestRule.setContent {
            MyApplicationTheme {
                WelcomeScreen(viewModel = viewModel)
            }
        }

        // Verify title and benefits are displayed
        composeTestRule.onNodeWithText("Welcome to AgriTrack").assertIsDisplayed()
        composeTestRule.onNodeWithText("Track Your Farm").assertIsDisplayed()
        composeTestRule.onNodeWithText("Know Your Costs").assertIsDisplayed()
        composeTestRule.onNodeWithText("Know Your Profit").assertIsDisplayed()

        // Verify buttons
        composeTestRule.onNodeWithText("Create Account").assertIsDisplayed()
        composeTestRule.onNodeWithText("Login").assertIsDisplayed()
    }
}
