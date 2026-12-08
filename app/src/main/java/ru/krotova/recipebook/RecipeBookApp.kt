package ru.krotova.recipebook

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.krotova.recipebook.ui.RecipeViewModel
import ru.krotova.recipebook.ui.screens.AboutScreen
import ru.krotova.recipebook.ui.screens.AddEditRecipeScreen
import ru.krotova.recipebook.ui.screens.CatalogScreen
import ru.krotova.recipebook.ui.screens.FavoritesScreen
import ru.krotova.recipebook.ui.screens.HomeScreen
import ru.krotova.recipebook.ui.screens.ProfileScreen
import ru.krotova.recipebook.ui.screens.RecipeDetailScreen
import ru.krotova.recipebook.ui.screens.SearchScreen
import ru.krotova.recipebook.ui.theme.CardIvory
import ru.krotova.recipebook.ui.theme.InkMuted
import ru.krotova.recipebook.ui.theme.Paper
import ru.krotova.recipebook.ui.theme.RecipeBookTheme
import ru.krotova.recipebook.ui.theme.Terracotta

private data class Tab(val route: String, val label: String, val filled: ImageVector, val outline: ImageVector)

private val tabs = listOf(
    Tab("home", "Главная", Icons.Filled.Home, Icons.Outlined.Home),
    Tab("catalog", "Каталог", Icons.AutoMirrored.Filled.List, Icons.AutoMirrored.Outlined.List),
    Tab("favorites", "Избранное", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    Tab("profile", "Профиль", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun RecipeBookApp(vm: RecipeViewModel = viewModel()) {
    RecipeBookTheme {
        val nav = rememberNavController()
        val back by nav.currentBackStackEntryAsState()
        val route = back?.destination?.route ?: "home"
        val onTab = tabs.any { route == it.route }

        Scaffold(
            containerColor = Paper,
            bottomBar = {
                if (onTab) {
                    NavigationBar(containerColor = CardIvory) {
                        tabs.forEach { tab ->
                            val selected = route == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    nav.navigate(tab.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(if (selected) tab.filled else tab.outline, tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Terracotta,
                                    selectedTextColor = Terracotta,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted,
                                    indicatorColor = Color(0xFFF3D9D0)
                                )
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (route == "home") {
                    FloatingActionButton(
                        onClick = { nav.navigate("add") },
                        containerColor = Terracotta,
                        contentColor = Color.White
                    ) { Icon(Icons.Default.Add, "Добавить рецепт") }
                }
            }
        ) { padding ->
            NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
                composable("home") {
                    HomeScreen(
                        vm,
                        onSearch = { nav.navigate("search") },
                        onRecipe = { nav.navigate("recipe/$it") },
                        onRandom = { vm.randomId()?.let { nav.navigate("recipe/$it") } }
                    )
                }
                composable("catalog") {
                    CatalogScreen(vm, onRecipe = { nav.navigate("recipe/$it") }, onSearch = { nav.navigate("search") })
                }
                composable("favorites") {
                    FavoritesScreen(vm, onRecipe = { nav.navigate("recipe/$it") })
                }
                composable("profile") {
                    ProfileScreen(vm, onAbout = { nav.navigate("about") })
                }
                composable("search") {
                    SearchScreen(vm, onBack = { nav.popBackStack() }, onRecipe = { nav.navigate("recipe/$it") })
                }
                composable("about") { AboutScreen(onBack = { nav.popBackStack() }) }
                composable("add") {
                    AddEditRecipeScreen(vm, null, onBack = { nav.popBackStack() }, onSaved = { id ->
                        nav.popBackStack()
                        nav.navigate("recipe/$id")
                    })
                }
                composable(
                    "recipe/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { entry ->
                    RecipeDetailScreen(
                        vm,
                        entry.arguments!!.getLong("id"),
                        onBack = { nav.popBackStack() },
                        onEdit = { nav.navigate("edit/$it") }
                    )
                }
                composable(
                    "edit/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { entry ->
                    val id = entry.arguments!!.getLong("id")
                    val recipes by vm.recipes.collectAsState()
                    val existing = recipes.find { it.id == id }
                    AddEditRecipeScreen(vm, existing, onBack = { nav.popBackStack() }, onSaved = { nav.popBackStack() })
                }
            }
        }
    }
}
