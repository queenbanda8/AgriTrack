package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.AppScreen
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.screens.RegisterScreen
import com.example.myapplication.ui.screens.WelcomeScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AgriTrackUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun AUTH_LOG_001_loginScreen_rendersCorrectly() {
        val viewModel = AgriTrackViewModel()
        composeTestRule.setContent {
            MyApplicationTheme {
                LoginScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Welcome Back").assertIsDisplayed()
        composeTestRule.onNodeWithText("Login").assertIsDisplayed()
    }

    @Test
    fun AUTH_REG_001_registerScreen_rendersCorrectly() {
        val viewModel = AgriTrackViewModel()
        composeTestRule.setContent {
            MyApplicationTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Create Your Account").assertIsDisplayed()
        composeTestRule.onNodeWithText("Create Account").assertIsDisplayed()
    }

    @Test
    fun WELCOME_screen_navigation() {
        val viewModel = AgriTrackViewModel()
        composeTestRule.setContent {
            MyApplicationTheme {
                WelcomeScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Create Account").performClick()
        assertEquals(AppScreen.REGISTER, viewModel.currentScreen)
    }
}
