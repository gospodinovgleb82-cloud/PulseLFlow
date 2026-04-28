package com.example.pulseflow.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pulseflow.viewmodel.AuthViewModel
import com.example.pulseflow.viewmodel.PulseViewModel

@Composable
fun MainScreen(viewModel: PulseViewModel, authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val tracks by viewModel.topTracks.collectAsState()

    val items = listOf(
        Triple("Orbit", Icons.Filled.Home, "Орбита"),
        Triple("Player", Icons.Filled.PlayArrow, "Плеер"),
        Triple("Library", Icons.Filled.QueueMusic, "Библиотека"),
        Triple("Albums", Icons.Filled.Album, "Альбомы"),
        Triple("Profile", Icons.Filled.Person, "Профиль")
    )

    val showBottomBar = currentRoute != "Artist" && currentRoute != "AlbumDetail"

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    items.forEach { (route, icon, label) ->
                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            selected = currentRoute == route || (currentRoute == null && route == "Orbit"),
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.background,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "Orbit",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("Orbit") { HomeScreen(viewModel) }
            composable("Player") { PlayerScreen(viewModel) }
            composable("Library") {
                LibraryScreen(
                    viewModel = viewModel,
                    onArtistClick = { artistName ->
                        viewModel.selectArtist(artistName)
                        navController.navigate("Artist")
                    }
                )
            }
            composable("Albums") {
                AlbumsScreen(
                    viewModel = viewModel,
                    onAlbumClick = { album ->
                        viewModel.selectAlbum(album.name)
                        navController.navigate("AlbumDetail")
                    }
                )
            }
            composable("Profile") { ProfileScreen(authViewModel) }
            composable("Artist") {
                val artist by viewModel.selectedArtist.collectAsState()
                artist?.let {
                    ArtistScreen(
                        artist = it,
                        tracks = tracks,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable("AlbumDetail") {
                val album by viewModel.selectedAlbum.collectAsState()
                album?.let {
                    AlbumDetailScreen(
                        album = it,
                        tracks = tracks.filter { t -> t.albumName == it.name },
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineMedium
        )
    }
}