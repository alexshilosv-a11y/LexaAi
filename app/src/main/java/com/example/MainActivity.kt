package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.configureAppCheck
import com.example.ui.LexaViewModel
import com.example.ui.screens.LexaChatScreen
import com.example.ui.theme.LexaAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge layout
        enableEdgeToEdge()

        // STEP 3: Render Compose UI
        setContent {
            val viewModel: LexaViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            LexaAiTheme(
                theme = settings.theme,
                isDarkMode = settings.isDarkMode
            ) {
                LexaChatScreen(viewModel = viewModel)
            }
        }
    }
}
