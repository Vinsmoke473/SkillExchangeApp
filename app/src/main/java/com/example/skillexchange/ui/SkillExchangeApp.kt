package com.example.skillexchange.ui

import androidx.compose.animation.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.skillexchange.ai.GeminiService
import com.example.skillexchange.ui.auth.*
import com.example.skillexchange.ui.screens.*
import com.example.skillexchange.ui.viewmodel.AIViewModel
import com.example.skillexchange.ui.viewmodel.ProfileViewModel
import com.example.skillexchange.ui.viewmodel.SkillBoardViewModel

@Composable
fun SkillExchangeApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    val authViewModel: AuthViewModel = viewModel()
    val skillBoardViewModel: SkillBoardViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    
    val geminiService = remember { GeminiService("YOUR_GEMINI_API_KEY") // TODO: supply your own key; never commit a real one }
    val aiViewModel = remember { AIViewModel(geminiService) }

    val currentUserState = authViewModel.user.collectAsState()
    val currentUser = currentUserState.value
    
    val userData by profileViewModel.user.collectAsState()

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            profileViewModel.loadUser(currentUser.uid)
        } else {
            profileViewModel.clearState()
        }
    }

    val startDestination = if (currentUser != null) "dashboard" else "login"

    Scaffold(
        bottomBar = {
            if (currentDestination?.route in listOf("dashboard", "skill_board", "profile")) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    val navItems = listOf(
                        Screen.Dashboard,
                        Screen.SkillBoard,
                        Screen.Profile
                    )
                    navItems.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            icon = { 
                                Icon(
                                    if (selected) screen.selectedIcon else screen.icon, 
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                ) 
                            },
                            label = { Text(screen.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() + slideInHorizontally() },
            exitTransition = { fadeOut() + slideOutHorizontally() }
        ) {
            composable("login") {
                LoginScreen(
                    onLoginSuccess = { 
                        navController.navigate("dashboard") { 
                            popUpTo("login") { inclusive = true } 
                        } 
                    },
                    onNavigateToRegister = { navController.navigate("register") },
                    viewModel = authViewModel
                )
            }
            composable("register") {
                RegisterScreen(
                    onRegisterSuccess = { 
                        navController.navigate("dashboard") { 
                            popUpTo("register") { inclusive = true } 
                        } 
                    },
                    onNavigateToLogin = { navController.navigate("login") },
                    viewModel = authViewModel
                )
            }
            composable("dashboard") {
                DashboardScreen(
                    onCreateProfile = { navController.navigate("edit_profile") },
                    onPostNeed = { navController.navigate("create_post") },
                    onViewSkills = { navController.navigate("skill_board") },
                    onSwapOffers = { navController.navigate("skill_board") },
                    onAIAssistant = { navController.navigate("ai_assistant") },
                    onLogout = { 
                        authViewModel.logout()
                        navController.navigate("login") { 
                            popUpTo(0) { inclusive = true } 
                        }
                    },
                    profileViewModel = profileViewModel
                )
            }
            composable("skill_board") {
                SkillBoardScreen(
                    viewModel = skillBoardViewModel,
                    onPostClick = { post ->
                        navController.navigate("post_detail/${post.id}")
                    },
                    onCreatePostClick = {
                        navController.navigate("create_post")
                    }
                )
            }
            composable("create_post") {
                CreatePostScreen(
                    userId = currentUser?.uid ?: "",
                    userName = userData?.name ?: "Neighbor",
                    onBackClick = { navController.popBackStack() },
                    onPostCreated = { navController.popBackStack() },
                    viewModel = skillBoardViewModel
                )
            }
            composable(
                route = "post_detail/{postId}",
                arguments = listOf(navArgument("postId") { type = NavType.StringType })
            ) { backStackEntry ->
                val postId = backStackEntry.arguments?.getString("postId")
                val posts by skillBoardViewModel.posts.collectAsState()
                val post = posts.find { it.id == postId }
                
                if (post != null) {
                    PostDetailScreen(
                        post = post,
                        currentUserId = currentUser?.uid ?: "",
                        currentUserName = userData?.name ?: "Neighbor",
                        onBackClick = { navController.popBackStack() },
                        aiViewModel = aiViewModel
                    )
                }
            }
            composable("profile") {
                ProfileScreen(
                    userId = currentUser?.uid ?: "",
                    onEditProfile = { navController.navigate("edit_profile") },
                    viewModel = profileViewModel
                )
            }
            composable("edit_profile") {
                EditProfileScreen(
                    userId = currentUser?.uid ?: "",
                    onBack = { navController.popBackStack() },
                    viewModel = profileViewModel,
                    aiViewModel = aiViewModel
                )
            }
            composable("ai_assistant") {
                AIScreen(
                    onBack = { navController.popBackStack() },
                    viewModel = aiViewModel
                )
            }
        }
    }
}

sealed class Screen(
    val route: String, 
    val label: String, 
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    object Dashboard : Screen("dashboard", "Home", Icons.Default.Home, Icons.Default.Home)
    object SkillBoard : Screen("skill_board", "Board", Icons.Default.List, Icons.Default.List)
    object Profile : Screen("profile", "Profile", Icons.Default.Person, Icons.Default.Person)
}
