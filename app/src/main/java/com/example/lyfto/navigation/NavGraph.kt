// File: app/src/main/java/com/example/lyfto/navigation/NavGraph.kt

package com.example.lyfto.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

// ── Addiction Screens ─────────────────────────────────────────────────────────
import com.example.lyfto.addiction.screens.AddictionScreen
import com.example.lyfto.addiction.screens.AddictionViewModel
import com.example.lyfto.addiction.screens.AddLogScreen
import com.example.lyfto.addiction.screens.AnalyticsScreen
import com.example.lyfto.addiction.screens.JournalScreen
import com.example.lyfto.addiction.screens.RelapseDetailScreen
import com.example.lyfto.addiction.screens.RelapseHistoryScreen
import com.example.lyfto.addiction.screens.RelapseScreen
import com.example.lyfto.addiction.screens.StreakScreen

// ── Other Screens ─────────────────────────────────────────────────────────────
import com.example.lyfto.screens.auth.ForgotPasswordScreen
import com.example.lyfto.screens.auth.LoginScreen
import com.example.lyfto.screens.auth.SignupScreen
import com.example.lyfto.diet.screens.AddFoodScreen
import com.example.lyfto.diet.screens.DietScreen
import com.example.lyfto.health.screens.AddHealthLogScreen
import com.example.lyfto.health.screens.HealthScreen
import com.example.lyfto.screens.home.HomeScreen
import com.example.lyfto.screens.onboarding.OnboardingScreen
import com.example.lyfto.screens.profile.ProfileScreen
import com.example.lyfto.screens.splash.SplashScreen

// ── Route Constants ───────────────────────────────────────────────────────────
object Routes {
    // Auth
    const val SPLASH            = "splash"
    const val ONBOARDING        = "onboarding"
    const val LOGIN             = "login"
    const val SIGNUP            = "signup"
    const val FORGOT_PASSWORD   = "forgot_password"

    // Main tabs
    const val HOME              = "home"
    const val DIET              = "diet"
    const val ADD_FOOD          = "add_food"
    const val HEALTH            = "health"
    const val ADD_HEALTH_LOG    = "add_health_log"
    const val PROFILE           = "profile"

    // Addiction module
    const val ADDICTION         = "addiction"
    const val ADD_ADDICTION_LOG = "add_addiction_log"
    const val RELAPSE           = "relapse"
    const val STREAK            = "streak"
    const val ANALYTICS         = "analytics"
    const val RELAPSE_HISTORY   = "relapse_history"
    const val RELAPSE_DETAIL    = "relapse_detail/{logId}"
    const val JOURNAL           = "journal"

    // Helper to build relapse detail route
    fun relapseDetail(logId: String) = "relapse_detail/$logId"
}

private val bottomNavRoutes = setOf(
    Routes.HOME,
    Routes.DIET,
    Routes.ADDICTION,
    Routes.HEALTH,
    Routes.PROFILE
)

@Composable
fun LyftoNavGraph(
    navController    : NavHostController = rememberNavController(),
    startDestination : String            = Routes.SPLASH
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute      = navBackStackEntry?.destination?.route
    val showBottomBar     = currentRoute in bottomNavRoutes

    // ONE shared ViewModel scoped to the NavGraph — survives screen changes
    val addictionViewModel: AddictionViewModel = viewModel()

    Scaffold(
        bottomBar = {
            if (showBottomBar) BottomNavBar(navController = navController)
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = startDestination,
            modifier         = Modifier.padding(innerPadding)
        ) {
            // ── Auth Flow ─────────────────────────────────────────────────────
            composable(Routes.SPLASH) {
                SplashScreen(
                    onNavigateToOnboarding = {
                        navController.navigate(Routes.ONBOARDING) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                    onNavigateToHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onNavigateToLogin = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    onNavigateToSignup         = { navController.navigate(Routes.SIGNUP) },
                    onNavigateToForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                    onLoginSuccess             = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.SIGNUP) {
                SignupScreen(
                    onNavigateToLogin = { navController.popBackStack() },
                    onSignupSuccess   = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(onNavigateBack = { navController.popBackStack() })
            }

            // ── Main Tabs ─────────────────────────────────────────────────────
            composable(Routes.HOME) {
                HomeScreen(
                    onNavigateToDiet      = { navController.navigate(Routes.DIET) },
                    onNavigateToAddiction = { navController.navigate(Routes.ADDICTION) },
                    onNavigateToHealth    = { navController.navigate(Routes.HEALTH) }
                )
            }

            composable(Routes.DIET) {
                DietScreen(onNavigateToAddFood = { navController.navigate(Routes.ADD_FOOD) })
            }

            composable(Routes.ADD_FOOD) {
                AddFoodScreen(onNavigateBack = { navController.popBackStack() })
            }

            // ── Health ────────────────────────────────────────────────────────
            composable(Routes.HEALTH) {
                HealthScreen(onNavigateToAddLog = { navController.navigate(Routes.ADD_HEALTH_LOG) })
            }

            composable(Routes.ADD_HEALTH_LOG) {
                AddHealthLogScreen(onNavigateBack = { navController.popBackStack() })
            }

            // ── Profile ───────────────────────────────────────────────────────
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onLogout = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            // ═════════════════════════════════════════════════════════════════
            // ADDICTION MODULE
            // ═════════════════════════════════════════════════════════════════

            // Main addiction dashboard
            composable(Routes.ADDICTION) {
                AddictionScreen(
                    onNavigateToAddLog         = { navController.navigate(Routes.ADD_ADDICTION_LOG) },
                    onNavigateToRelapse        = { navController.navigate(Routes.RELAPSE) },
                    onNavigateToStreak         = { navController.navigate(Routes.STREAK) },
                    onNavigateToAnalytics      = { navController.navigate(Routes.ANALYTICS) },
                    onNavigateToRelapseHistory = { navController.navigate(Routes.RELAPSE_HISTORY) },
                    onNavigateToJournal        = { navController.navigate(Routes.JOURNAL) },
                    viewModel                  = addictionViewModel
                )
            }

            // Daily clean/urge log
            composable(Routes.ADD_ADDICTION_LOG) {
                AddLogScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel      = addictionViewModel
                )
            }

            // Relapse reflection flow (3-step)
            composable(Routes.RELAPSE) {
                RelapseScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel      = addictionViewModel
                )
            }

            // Streak detail + recovery calendar
            composable(Routes.STREAK) {
                StreakScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel      = addictionViewModel
                )
            }

            // Behavioral analytics + pattern insights
            composable(Routes.ANALYTICS) {
                AnalyticsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel      = addictionViewModel
                )
            }

            // Relapse history list
            composable(Routes.RELAPSE_HISTORY) {
                RelapseHistoryScreen(
                    onNavigateBack     = { navController.popBackStack() },
                    onNavigateToDetail = { logId ->
                        navController.navigate(Routes.relapseDetail(logId))
                    },
                    viewModel          = addictionViewModel
                )
            }

            // Individual relapse detail
            composable(Routes.RELAPSE_DETAIL) { backStackEntry ->
                RelapseDetailScreen(
                    logId          = backStackEntry.arguments?.getString("logId") ?: "",
                    onNavigateBack = { navController.popBackStack() },
                    viewModel      = addictionViewModel
                )
            }

            // Daily journal
            composable(Routes.JOURNAL) {
                JournalScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel      = addictionViewModel
                )
            }
        }
    }
}