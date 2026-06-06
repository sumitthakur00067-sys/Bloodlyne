package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AuthState
import com.example.data.BloodlyneViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardAndNav
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: BloodlyneViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-Edge display support matching guidelines
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val authState by viewModel.authState.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    when (val currentAuth = authState) {
                        is AuthState.LoggedOut -> {
                            AuthScreen(
                                viewModel = viewModel,
                                errorMessage = null,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is AuthState.NeedsOnboarding -> {
                            OnboardingScreen(
                                viewModel = viewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is AuthState.LoggedIn -> {
                            DashboardAndNav(
                                viewModel = viewModel,
                                user = currentAuth.user,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is AuthState.AuthError -> {
                            AuthScreen(
                                viewModel = viewModel,
                                errorMessage = currentAuth.errorText,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
