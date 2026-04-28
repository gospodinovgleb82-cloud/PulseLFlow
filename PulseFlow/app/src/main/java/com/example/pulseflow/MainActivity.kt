package com.example.pulseflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.pulseflow.data.local.AppDatabase
import com.example.pulseflow.data.repository.AlbumRepository
import com.example.pulseflow.data.repository.ArtistRepository
import com.example.pulseflow.data.repository.TrackRepository
import com.example.pulseflow.data.repository.UserRepository
import com.example.pulseflow.ui.screens.AuthScreen
import com.example.pulseflow.ui.screens.MainScreen
import com.example.pulseflow.ui.screens.OnboardingScreen
import com.example.pulseflow.ui.theme.PulseFlowTheme
import com.example.pulseflow.viewmodel.AuthViewModel
import com.example.pulseflow.viewmodel.AuthViewModelFactory
import com.example.pulseflow.viewmodel.PulseViewModel
import com.example.pulseflow.viewmodel.PulseViewModelFactory

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getInstance(this) }
    private val trackRepository by lazy { TrackRepository(database.trackDao()) }
    private val userRepository by lazy { UserRepository(database.userDao()) }
    private val artistRepository by lazy { ArtistRepository(database.artistDao()) }
    private val albumRepository by lazy { AlbumRepository(database.albumDao()) }

    private val pulseViewModel by viewModels<PulseViewModel> {
        PulseViewModelFactory(application, trackRepository, artistRepository, albumRepository)
    }
    private val authViewModel by viewModels<AuthViewModel> {
        AuthViewModelFactory(application, userRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pulseViewModel.loadDefaultData()

        setContent {
            PulseFlowTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(pulseViewModel, authViewModel)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    pulseViewModel: PulseViewModel,
    authViewModel: AuthViewModel
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    var showLogin by remember { mutableStateOf(false) }
    var showRegister by remember { mutableStateOf(false) }

    when {
        isLoggedIn -> MainScreen(pulseViewModel, authViewModel)
        showLogin -> AuthScreen(
            isLogin = true,
            authViewModel = authViewModel,
            onBack = { showLogin = false },
            onSuccess = { showLogin = false }
        )
        showRegister -> AuthScreen(
            isLogin = false,
            authViewModel = authViewModel,
            onBack = { showRegister = false },
            onSuccess = { showRegister = false }
        )
        else -> OnboardingScreen(
            onLoginClick = { showLogin = true },
            onRegisterClick = { showRegister = true }
        )
    }
}