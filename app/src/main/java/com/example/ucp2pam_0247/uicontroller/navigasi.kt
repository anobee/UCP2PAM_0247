package com.example.ucp2pam_0247.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ucp2pam_0247.TernakApplication
import com.example.ucp2pam_0247.uicontroller.Route.DestinasiFormHewan
import com.example.ucp2pam_0247.uicontroller.Route.DestinasiHewan
import com.example.ucp2pam_0247.uicontroller.Route.DestinasiLogin
import com.example.ucp2pam_0247.view.FormHewanScreen
import com.example.ucp2pam_0247.view.HewanScreen
import com.example.ucp2pam_0247.view.LoginScreen
import com.example.ucp2pam_0247.viewmodel.AkunViewModel
import com.example.ucp2pam_0247.viewmodel.TernakViewModel

@Composable
fun TernakApp(
    navController: NavHostController
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as TernakApplication).container

    val akunViewModel: AkunViewModel = viewModel(
        factory = AkunViewModel.Factory(
            akunRepository = appContainer.akunRepository,
            tokenManager = appContainer.tokenManager
        )
    )

    val ternakViewModel: TernakViewModel = viewModel(
        factory = TernakViewModel.Factory(
            ternakRepository = appContainer.ternakRepository,
            tokenManager = appContainer.tokenManager
        )
    )

    val storedToken by appContainer.tokenManager.token.collectAsState(initial = null)

    LaunchedEffect(storedToken) {
        if (!storedToken.isNullOrEmpty()) {
            navController.navigate(DestinasiHewan.route) {
                popUpTo(DestinasiLogin.route) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route
    ) {
        composable(route = DestinasiLogin.route) {
            LoginScreen(
                akunViewModel = akunViewModel,
                onLoginSuccess = {
                    navController.navigate(DestinasiHewan.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = DestinasiHewan.route) {
            HewanScreen(
                ternakViewModel = ternakViewModel,
                akunViewModel = akunViewModel,
                onTambahHewan = {
                    navController.navigate(DestinasiFormHewan.route)
                },
                onEditHewan = { hewanId ->
                    navController.navigate("${DestinasiFormHewan.route}/$hewanId")
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiHewan.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = DestinasiFormHewan.route) {
            FormHewanScreen(
                ternakViewModel = ternakViewModel,
                hewanId = null,
                onSimpan = { navController.popBackStack() },
                onKembali = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiFormHewan.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiFormHewan.hewanIdArg) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(DestinasiFormHewan.hewanIdArg)
            FormHewanScreen(
                ternakViewModel = ternakViewModel,
                hewanId = hewanId,
                onSimpan = { navController.popBackStack() },
                onKembali = { navController.popBackStack() }
            )
        }
    }
}
