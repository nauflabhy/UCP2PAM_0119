package com.example.ucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.navigation.AppNavHost
import com.example.ucp2.ui.theme.UCP2Theme
import com.example.ucp2.viewmodel.AuthViewModel
import com.example.ucp2.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TernakApp).container
        val factory = ViewModelFactory(
            authRepository = container.authRepository,
            katalogRepository = container.katalogRepository,
            tokenManager = container.tokenManager
        )

        setContent {
            UCP2Theme {
                // AuthViewModel dibuat di level Activity agar dipakai bersama
                // oleh LoginScreen dan logika logout.
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                AppNavHost(authViewModel = authViewModel, factory = factory)
            }
        }
    }
}
