package com.t4.app.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.t4.app.auth.AuthRepository
import com.t4.app.data.Api
import com.t4.app.ui.components.LocalToaster
import com.t4.app.ui.components.Toaster
import com.t4.app.ui.screens.AuthScreen
import com.t4.app.ui.screens.CarsScreen
import com.t4.app.ui.screens.DataFetchingScreen
import com.t4.app.ui.screens.HomeScreen
import com.t4.app.ui.screens.ParamsScreen
import com.t4.app.ui.screens.PasswordResetScreen
import com.t4.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow

@Composable
fun T4AppUi(
    api: Api,
    auth: AuthRepository,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    deepLinks: Flow<Any>,
    nav: NavHostController = rememberNavController(),
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toaster = remember { Toaster(snackbar, scope) }
    val user by auth.user.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(deepLinks) {
        deepLinks.collect { route ->
            nav.navigate(route) { popUpTo(HomeRoute) }
        }
    }

    CompositionLocalProvider(LocalToaster provides toaster) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { padding ->
            NavHost(nav, startDestination = HomeRoute, modifier = Modifier.padding(padding)) {
                composable<HomeRoute> {
                    HomeScreen(
                        signedIn = user != null,
                        themeMode = themeMode,
                        onThemeChange = onThemeChange,
                        onNavigate = { nav.navigate(it) },
                        onSignOut = { auth.signOut() },
                    )
                }
                composable<DataFetchingRoute> { DataFetchingScreen(api, userId = user?.id, onBack = nav::popBackStack) }
                composable<VirtualizedListRoute> { CarsScreen(api, onBack = nav::popBackStack) }
                composable<ParamsRoute> {
                    ParamsScreen(it.toRoute<ParamsRoute>().id, onHome = { nav.popBackStack(HomeRoute, false) })
                }
                composable<SignInRoute> { AuthScreen(auth, signUp = false, signedIn = user != null, nav = nav) }
                composable<SignUpRoute> { AuthScreen(auth, signUp = true, signedIn = user != null, nav = nav) }
                composable<PasswordResetRoute> { PasswordResetScreen(auth, newPassword = false, nav = nav) }
                composable<UpdatePasswordRoute> { PasswordResetScreen(auth, newPassword = true, nav = nav) }
            }
        }
    }
}
