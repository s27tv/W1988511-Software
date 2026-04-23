package com.example.mindtrackapp.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mindtrackapp.screens.HabitScreen
import com.example.mindtrackapp.screens.HomeScreen
import com.example.mindtrackapp.screens.InsightsScreen
import com.example.mindtrackapp.screens.JournalScreen
import com.example.mindtrackapp.screens.LoginScreen
import com.example.mindtrackapp.screens.MoodScreen
import com.example.mindtrackapp.screens.ProfileScreen
import com.example.mindtrackapp.screens.SignupScreen
import com.example.mindtrackapp.screens.WelcomeScreen
import com.example.mindtrackapp.viewmodel.MindTrackViewModel

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val SIGNUP = "signup"

    const val HOME = "home"
    const val HOME_ROUTE = "home?showWelcome={showWelcome}"

    const val HABITS = "habits"
    const val MOOD = "mood"
    const val JOURNAL = "journal"
    const val INSIGHTS = "insights"
    const val PROFILE = "profile"
}

@Composable
fun AppNav(vm: MindTrackViewModel) {
    val nav = rememberNavController()

    val hasSeenWelcome by vm.hasSeenWelcome.collectAsState(initial = null)

    if (hasSeenWelcome == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val navBackStackEntry = nav.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    val showBottomBar = currentRoute?.startsWith(Routes.HOME) == true || currentRoute in listOf(
        Routes.HABITS,
        Routes.MOOD,
        Routes.JOURNAL,
        Routes.INSIGHTS,
        Routes.PROFILE
    )

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (showBottomBar) {
                BottomBar(nav)
            }
        }
    ) { padding ->
        val screenPadding = PaddingValues(
            top = padding.calculateTopPadding(),
            bottom = 89.dp
        )

        NavHost(
            navController = nav,
            startDestination = if (hasSeenWelcome == true) Routes.HOME else Routes.WELCOME,
            enterTransition = {
                fadeIn(animationSpec = tween(450))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(450))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(500))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(500))
            }
        ) {
            composable(Routes.WELCOME) {
                WelcomeScreen(
                    onBeginClick = {
                        vm.triggerHomeWelcome()
                        vm.markWelcomeSeen()
                        nav.navigate(Routes.HOME) {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    vm = vm,
                    onLoginSuccess = {
                        nav.navigate("home?showWelcome=false") {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                            launchSingleTop = true
                            restoreState = false
                        }
                    },
                    onGoToSignup = {
                        nav.navigate(Routes.SIGNUP) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.SIGNUP) {
                SignupScreen(
                    vm = vm,
                    onSignupSuccess = {
                        nav.navigate("home?showWelcome=false") {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                            launchSingleTop = true
                            restoreState = false
                        }
                    },
                    onGoToLogin = {
                        nav.navigate(Routes.LOGIN) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    vm = vm,
                    padding = screenPadding,
                    onGoToMood = {
                        nav.navigate(Routes.MOOD) {
                            popUpTo(nav.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onGoToHabits = {
                        nav.navigate(Routes.HABITS) {
                            popUpTo(nav.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onGoToInsights = {
                        nav.navigate(Routes.INSIGHTS) {
                            popUpTo(nav.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Routes.HABITS) {
                HabitScreen(
                    vm = vm,
                    padding = screenPadding,
                    onLoginRequired = { nav.navigate(Routes.LOGIN) },
                    onSignupRequired = { nav.navigate(Routes.SIGNUP) }
                )
            }

            composable(Routes.MOOD) {
                MoodScreen(
                    vm = vm,
                    padding = screenPadding,
                    onLoginRequired = { nav.navigate(Routes.LOGIN) },
                    onSignupRequired = { nav.navigate(Routes.SIGNUP) }
                )
            }

            composable(Routes.JOURNAL) {
                JournalScreen(
                    vm = vm,
                    padding = screenPadding,
                    onLoginRequired = { nav.navigate(Routes.LOGIN) },
                    onSignupRequired = { nav.navigate(Routes.SIGNUP) }
                )
            }

            composable(Routes.INSIGHTS) {
                InsightsScreen(
                    vm = vm,
                    padding = screenPadding
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    vm = vm,
                    padding = screenPadding,
                    onLoginClick = { nav.navigate(Routes.LOGIN) },
                    onSignupClick = { nav.navigate(Routes.SIGNUP) }
                )
            }
        }
    }
}