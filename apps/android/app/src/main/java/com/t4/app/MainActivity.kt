package com.t4.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import com.t4.app.ui.T4AppUi
import com.t4.app.ui.UpdatePasswordRoute
import com.t4.app.ui.routeFor
import com.t4.app.ui.theme.T4Theme
import com.t4.app.ui.theme.ThemeMode
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val deepLinks = Channel<Any>(Channel.CONFLATED)
    private val app get() = application as T4Application

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        var theme by mutableStateOf(
            runCatching { ThemeMode.valueOf(prefs.getString("theme", null)!!) }.getOrDefault(ThemeMode.System),
        )
        setContent {
            T4Theme(theme) {
                T4AppUi(
                    api = app.api,
                    auth = app.auth,
                    themeMode = theme,
                    onThemeChange = {
                        theme = it
                        prefs.edit { putString("theme", it.name) }
                    },
                    deepLinks = deepLinks.receiveAsFlow(),
                )
            }
        }
        if (savedInstanceState == null) handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent) {
        val uri = intent.data ?: return
        lifecycleScope.launch {
            val wasAuth = app.auth.handleDeeplink(intent) { deepLinks.trySend(UpdatePasswordRoute) }
            if (!wasAuth) routeFor(uri)?.let(deepLinks::trySend)
        }
    }
}
