package com.t4.app.ui.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** App-wide toast, the Compose counterpart of Tamagui's `useToastController`. */
class Toaster(private val host: SnackbarHostState, private val scope: CoroutineScope) {
    fun show(title: String, message: String? = null) {
        scope.launch {
            host.currentSnackbarData?.dismiss()
            host.showSnackbar(
                message = listOfNotNull(title, message).joinToString("\n"),
                withDismissAction = true,
                duration = SnackbarDuration.Short,
            )
        }
    }

    fun show(error: Throwable, title: String) = show(title, error.message)
}

val LocalToaster = staticCompositionLocalOf<Toaster> { error("No Toaster provided") }
