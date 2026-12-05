package com.example.andproject

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.andproject.ui.theme.AndprojectTheme

@Composable
fun StockApp(model: InventoryViewModel = viewModel()) {
    val storedProducts by model.products.collectAsStateWithLifecycle()
    val products = storedProducts.orEmpty()
    val darkTheme by model.darkTheme.collectAsStateWithLifecycle()
    val busy by model.busy.collectAsStateWithLifecycle()
    val catalog by model.catalog.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }
    val snackbar = remember { SnackbarHostState() }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) model.exportCsv(uri)
    }
    LaunchedEffect(model) { model.events.collect { snackbar.showSnackbar(it) } }

    AndprojectTheme(darkTheme = darkTheme, dynamicColor = false) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (storedProducts == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                    NavHost(navController = nav, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                summary = products.summary(),
                                onInventory = { nav.navigate("inventory") },
                                onAdd = { nav.navigate("add") },
                                onCatalog = { nav.navigate("catalog") },
                                onSettings = { nav.navigate("settings") }
                            )
                        }
                        composable("inventory") {
                            InventoryScreen(products, back) { id -> nav.navigate("product/$id") }
                        }
                        composable("add") {
                            AddProductScreen(busy = busy, onBack = back) { name, quantity, category ->
                                model.save(null, name, quantity, category) {
                                    nav.navigate("inventory") { popUpTo("home"); launchSingleTop = true }
                                }
                            }
                        }
                        composable(
                            "product/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })
                        ) { entry ->
                            val product = products.find { it.id == entry.arguments?.getString("id") }
                            if (product == null) {
                                StockPage("Product unavailable", back) { Text("This product is no longer in your inventory.") }
                            } else {
                                ProductDetails(
                                    product, busy, back, model::sell, model::restock,
                                    onEdit = { nav.navigate("edit/${product.id}") },
                                    onDelete = { model.delete(product, back) }
                                )
                            }
                        }
                        composable(
                            "edit/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })
                        ) { entry ->
                            val product = products.find { it.id == entry.arguments?.getString("id") }
                            if (product == null) {
                                StockPage("Product unavailable", back) { Text("This product is no longer in your inventory.") }
                            } else {
                                AddProductScreen(product, busy, back) { name, quantity, category ->
                                    model.save(product, name, quantity, category, back)
                                }
                            }
                        }
                        composable("catalog") {
                            CatalogScreen(
                                catalog, model.lastQuery, products.map { it.id }.toSet(), busy,
                                back, model::loadCatalog, model::retryCatalog, model::importProduct
                            )
                        }
                        composable("settings") {
                            SettingsScreen(darkTheme, busy, products.size, back, model::setDarkTheme) {
                                exporter.launch("qoyma-inventory.csv")
                            }
                        }
                    }
                }
            }
        }
    }
}