package com.hanoipetadoption.features.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.hanoipetadoption.ui.theme.SafePawsTheme

@Composable
fun HomeScreen(
    initialTab: Int = 0,
    onLogout: () -> Unit = {},
    onChangePassword: () -> Unit = {},
    onNavigateToAdminOps: () -> Unit = {}
) {
    DashboardScreen(
        initialTab = initialTab,
        userName = "Hưng ✨",
        onPetClick = { petId ->
            // Handle pet click
        },
        onSeeAllRecommendedClick = {
            // Handle see all recommended
        },
        onSeeAllNearbyClick = { 
            // Handle see all nearby
        },
        onChangePassword = onChangePassword,
        onNavigateToAdminOps = onNavigateToAdminOps,
        onLogout = onLogout
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    SafePawsTheme {
        HomeScreen()
    }
}

