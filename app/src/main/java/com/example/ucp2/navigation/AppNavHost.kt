package com.example.ucp2.navigation

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.ui.component.LoadingView
import com.example.ucp2.ui.screen.KatalogDetailScreen
import com.example.ucp2.ui.screen.KatalogFormScreen
import com.example.ucp2.ui.screen.KatalogListScreen
import com.example.ucp2.ui.screen.LoginScreen
import com.example.ucp2.ui.screen.RegisterScreen
import com.example.ucp2.viewmodel.AuthViewModel
import com.example.ucp2.viewmodel.KatalogViewModel
import com.example.ucp2.viewmodel.ViewModelFactory

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel,
    factory: ViewModelFactory,
    navController: NavHostController = rememberNavController()
) {
    // Tentukan halaman awal SEKALI berdasarkan ada/tidaknya token.
    // Tidak boleh berubah lagi, karena mengubah startDestination me-reset NavHost.
    var startDestination by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (startDestination == null) {
            startDestination = if (authViewModel.checkLoggedIn()) {
                Routes.KatalogList.route
            } else {
                Routes.Login.route
            }
        }
    }

    val start = startDestination
    if (start == null) {
        LoadingView()   // menunggu pembacaan token dari DataStore
        return
    }

    // Logout: hapus token lalu bersihkan seluruh back stack
    fun logout() {
        authViewModel.logout()
        navController.navigate(Routes.Login.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = start
    ) {

        // ---------- LOGIN ----------
        composable(Routes.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.KatalogList.route) {
                        popUpTo(Routes.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = {                      // <-- BARU
                    navController.navigate(Routes.Register.route)
                }
            )
        }

        // ---------- REGISTER ----------
        composable(Routes.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },   // kembali ke login
                onBackToLogin = { navController.popBackStack() }
            )
        }

        // ---------- DAFTAR ----------
        composable(Routes.KatalogList.route) {
            val vm: KatalogViewModel = viewModel(factory = factory)
            KatalogListScreen(
                viewModel = vm,
                onItemClick = { id ->
                    navController.navigate(Routes.KatalogDetail.createRoute(id))
                },
                onAddClick = {
                    navController.navigate(Routes.KatalogForm.createRoute())
                },
                onLogout = ::logout
            )
        }

        // ---------- DETAIL ----------
        composable(
            route = Routes.KatalogDetail.route,
            arguments = listOf(
                navArgument(Routes.KatalogDetail.ARG_ID) { type = NavType.IntType }
            )
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.KatalogDetail.ARG_ID)
                ?: return@composable
            val vm: KatalogViewModel = viewModel(factory = factory)
            KatalogDetailScreen(
                id = id,
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onEdit = { editId ->
                    navController.navigate(Routes.KatalogForm.createRoute(editId))
                },
                onDeleted = {
                    // Kembali ke daftar, melewati detail yang datanya sudah terhapus
                    navController.popBackStack(Routes.KatalogList.route, inclusive = false)
                }
            )
        }

        // ---------- FORM TAMBAH / EDIT ----------
        composable(
            route = Routes.KatalogForm.route,
            arguments = listOf(
                navArgument(Routes.KatalogForm.ARG_ID) {
                    type = NavType.IntType
                    defaultValue = Routes.KatalogForm.NO_ID
                }
            )
        ) { entry ->
            val id = entry.arguments
                ?.getInt(Routes.KatalogForm.ARG_ID)
                ?.takeIf { it != Routes.KatalogForm.NO_ID }
            val vm: KatalogViewModel = viewModel(factory = factory)
            KatalogFormScreen(
                id = id,
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}