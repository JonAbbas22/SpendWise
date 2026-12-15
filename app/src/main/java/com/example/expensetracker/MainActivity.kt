package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetracker.navigation.SpendWiseAppContent
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.viewmodel.AppSessionViewModel
import com.example.expensetracker.viewmodel.SpendWiseViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SpendWiseApp
        val factory = SpendWiseViewModelFactory(app.repository)

        setContent {
            val sessionViewModel: AppSessionViewModel = viewModel(factory = factory)
            val userSettings by sessionViewModel.userSettings.collectAsStateWithLifecycle()

            SpendWiseTheme(darkTheme = userSettings.isDarkTheme) {
                SpendWiseAppContent(
                    factory = factory,
                    sessionViewModel = sessionViewModel
                )
            }
        }
    }
}
