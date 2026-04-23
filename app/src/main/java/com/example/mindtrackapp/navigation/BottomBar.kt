package com.example.mindtrackapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

data class BottomItem(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
)

@Composable
fun BottomBar(nav: NavController) {
    val items = listOf(
        BottomItem(Routes.HOME, "Home") {
            Icon(Icons.Filled.Home, contentDescription = null)
        },
        BottomItem(Routes.HABITS, "Habits") {
            Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
        },
        BottomItem(Routes.MOOD, "Mood") {
            Icon(Icons.Filled.Favorite, contentDescription = null)
        },
        BottomItem(Routes.JOURNAL, "Journal") {
            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
        },
        BottomItem(Routes.INSIGHTS, "Insights") {
            Icon(Icons.Filled.BarChart, contentDescription = null)
        },
        BottomItem(Routes.PROFILE, "Profile") {
            Icon(Icons.Filled.Person, contentDescription = null)
        }
    )

    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = current == item.route,
                onClick = {
                    nav.navigate(item.route) {
                        popUpTo(nav.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { item.icon() },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                )
            )
        }
    }
}