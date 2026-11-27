package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.AppScreen
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: AgriTrackViewModel = viewModel()
                when (viewModel.currentScreen) {
                    AppScreen.SPLASH -> SplashScreen(viewModel)
                    AppScreen.WELCOME -> WelcomeScreen(viewModel)
                    AppScreen.LOGIN -> LoginScreen(viewModel)
                    AppScreen.REGISTER -> RegisterScreen(viewModel)
                    AppScreen.MAIN_APP -> MainAppScreen(viewModel)
                    AppScreen.DEV_TOOLS -> DevToolsScreen(onBack = { viewModel.currentScreen = AppScreen.LOGIN })
                }
            }
        }
    }
}
