package com.t4.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.t4.app.data.Api
import com.t4.app.ui.components.LoadState
import com.t4.app.ui.components.ScreenScaffold
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

@Composable
fun DataFetchingScreen(api: Api, userId: String?, onBack: () -> Unit) {
    var hello by remember { mutableStateOf<LoadState<String>>(LoadState.Loading) }
    var secret by remember { mutableStateOf<LoadState<String>>(LoadState.Loading) }

    // Reload when the user signs in or out so the protected route reflects the session.
    LaunchedEffect(userId) {
        coroutineScope {
            val h = async { LoadState.run { api.helloWorld("world") } }
            val s = async { LoadState.run { api.secretMessage() } }
            hello = h.await()
            secret = s.await()
        }
    }

    ScreenScaffold("Data Fetching", onBack) { padding ->
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Public Route", style = MaterialTheme.typography.titleMedium)
            StateText(hello)
            Text("Protected Route", style = MaterialTheme.typography.titleMedium)
            StateText(secret)
        }
    }
}

@Composable
private fun StateText(state: LoadState<String>) {
    when (state) {
        LoadState.Loading -> CircularProgressIndicator()
        is LoadState.Loaded -> Text(state.value)
        is LoadState.Failed -> Text(state.message, color = MaterialTheme.colorScheme.error)
    }
}
