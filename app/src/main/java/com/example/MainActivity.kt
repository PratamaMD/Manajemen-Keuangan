package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.FinanceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: FinanceViewModel = viewModel()
                val currentUser by viewModel.currentUser.collectAsState()

                if (currentUser != null) {
                    MainAppScreen(viewModel = viewModel)
                } else {
                    AuthScreen(
                        viewModel = viewModel,
                        onAuthSuccess = {
                            // Handled reactively by currentUser flow
                        }
                    )
                }
            }
        }
    }
}
