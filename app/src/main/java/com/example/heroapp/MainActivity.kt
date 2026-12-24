package com.example.heroapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.heroapp.favoriteHeroes.FavoriteHeroListScreen
import com.example.heroapp.heroDetail.HeroDetailScreen
import com.example.heroapp.heroList.HeroListScreen
import com.example.heroapp.ui.theme.HeroAppTheme
import com.example.heroapp.vsHero.VsScreen
import dagger.hilt.android.AndroidEntryPoint

private object Routes {
    const val HOME = "hero_list_screen"
    const val FAVORITES = "fav_hero_list"
    const val VERSUS = "versus"
    const val DETAIL = "hero_detail_screen/{dominantColor}/{heroId}"
}

data class BottomNavigationItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HeroAppTheme {
                val navController = rememberNavController()
                val items = remember {
                    listOf(
                        BottomNavigationItem(
                            route = Routes.HOME,
                            title = "Home",
                            selectedIcon = Icons.Filled.Home,
                            unselectedIcon = Icons.Outlined.Home
                        ),
                        BottomNavigationItem(
                            route = Routes.FAVORITES,
                            title = "Favorites",
                            selectedIcon = Icons.Filled.Favorite,
                            unselectedIcon = Icons.Outlined.Favorite
                        ),
                        BottomNavigationItem(
                            route = Routes.VERSUS,
                            title = "VS",
                            selectedIcon = Icons.Filled.Face,
                            unselectedIcon = Icons.Outlined.Face
                        )
                    )
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val showBottomBar = currentRoute in items.map(BottomNavigationItem::route) || currentRoute == null

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                items.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationBarItem(
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.title
                                            )
                                        },
                                        label = { Text(text = item.title) },
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.route) {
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
                        startDestination = Routes.HOME,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Routes.HOME) {
                            HeroListScreen(navController = navController)
                        }
                        composable(
                            Routes.DETAIL,
                            arguments = listOf(
                                navArgument("dominantColor") {
                                    type = NavType.IntType
                                },
                                navArgument("heroId") {
                                    type = NavType.StringType
                                }
                            )
                        ) { entry ->
                            val dominantColor = remember(entry.arguments) {
                                entry.arguments?.getInt("dominantColor")?.let(::Color) ?: Color(0xFF243B55)
                            }
                            HeroDetailScreen(
                                dominantColor = dominantColor,
                                navController = navController
                            )
                        }
                        composable(Routes.FAVORITES) {
                            FavoriteHeroListScreen(navController = navController)
                        }
                        composable(Routes.VERSUS) {
                            VsScreen()
                        }
                    }
                }
            }
        }
    }
}
