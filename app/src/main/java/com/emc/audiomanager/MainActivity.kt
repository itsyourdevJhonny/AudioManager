package com.emc.audiomanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.emc.audiomanager.navigation.BottomNavItem
import com.emc.audiomanager.navigation.Routes
import com.emc.audiomanager.navigation.bottomNavItems
import com.emc.audiomanager.ui.screens.AudioFeedScreen
import com.emc.audiomanager.ui.screens.AudioPermissionRequest
import com.emc.audiomanager.ui.screens.PlayScreenWithPermission
import com.emc.audiomanager.ui.theme.BlueDark
import com.emc.audiomanager.ui.theme.PrimaryColor
import com.emc.audiomanager.ui.theme.SecondaryColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SoundWaveApp()
        }
    }
}

@Composable
fun SoundWaveApp() {
    val mainNavController = rememberNavController()
    NavHost(mainNavController, startDestination = "home") {
        composable("home") { BottomNavigationContainer() }
    }
}

@Composable
fun BottomNavigationContainer() {
    val bottomNavController = rememberNavController()

    Scaffold(bottomBar = { BottomBar(bottomNavController) }) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = Routes.BottomHome.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(animationSpec = tween(500)) + slideInHorizontally(initialOffsetX = { 300 })
            },
            exitTransition = {
                fadeOut(animationSpec = tween(500)) + slideOutHorizontally(targetOffsetX = { -300 })
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(500)) + slideInHorizontally(initialOffsetX = { -300 })
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(500)) + slideOutHorizontally(targetOffsetX = { 300 })
            }
        ) {
            composable(Routes.BottomHome.route) {
                AudioPermissionRequest {
                    AudioFeedScreen(context = LocalContext.current)
                }
            }

            composable(Routes.BottomPlay.route) {
                PlayScreenWithPermission()
            }
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val items = bottomNavItems

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val gradientBrush = Brush.linearGradient(listOf(BlueDark, PrimaryColor, SecondaryColor))
    val unselectedBrush = Brush.linearGradient(listOf(Color.White, Color.White))

    NavigationBar(
        modifier = Modifier.height(70.dp),
        containerColor = Color.Black
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                icon = {
                    NavIcon(item, isSelected, gradientBrush, unselectedBrush)
                },
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
            )
        }
    }
}

@Composable
fun NavIcon(
    item: BottomNavItem,
    isSelected: Boolean,
    gradientBrush: Brush,
    unselectedBrush: Brush
) {
    Box(
        modifier = Modifier
            .background(
                if (isSelected) gradientBrush
                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)),
                CircleShape
            )
            .size(if (isSelected) 42.dp else Dp.Unspecified),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = "Gradient Icon",
            modifier = Modifier
                .graphicsLayer(alpha = 0.99f)
                .drawWithCache {
                    onDrawWithContent {
                        drawContent()
                        drawRect(
                            brush = if (isSelected) unselectedBrush else gradientBrush,
                            blendMode = BlendMode.SrcAtop
                        )
                    }
                },
            tint = Color.White
        )
    }
}
