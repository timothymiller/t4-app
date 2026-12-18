package com.t4.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.t4.app.R
import com.t4.app.ui.DataFetchingRoute
import com.t4.app.ui.ParamsRoute
import com.t4.app.ui.SignInRoute
import com.t4.app.ui.SignUpRoute
import com.t4.app.ui.VirtualizedListRoute
import com.t4.app.ui.components.LocalToaster
import com.t4.app.ui.theme.ThemeMode
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    signedIn: Boolean,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onNavigate: (Any) -> Unit,
    onSignOut: suspend () -> Unit,
) {
    val context = LocalContext.current
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    var showSheet by remember { mutableStateOf(false) }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Image(
                painterResource(R.drawable.t4_logo),
                contentDescription = "T4 logo",
                modifier = Modifier.size(128.dp).clip(RoundedCornerShape(16.dp)),
            )
            Text(
                "👋 Hello, T4 App",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            HorizontalDivider()
            Text(
                "Native Jetpack Compose, sharing one type-safe API with web.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            val linkStyle = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary))
            Text(
                buildAnnotatedString {
                    append("The T4 Stack is made by ")
                    withLink(LinkAnnotation.Url("https://twitter.com/ogtimothymiller", linkStyle)) { append("Tim Miller") }
                    append(", give it a star ")
                    withLink(LinkAnnotation.Url("https://github.com/timothymiller/t4-app", linkStyle)) { append("on GitHub") }
                    append(".")
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, "https://t4stack.com/".toUri()))
                }) { Text("Learn More…") }
                ThemeMenu(themeMode, onThemeChange)
            }

            Text("🦮🐴 App Demos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            Column(
                modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DemoButton("Virtualized List") { onNavigate(VirtualizedListRoute) }
                DemoButton("Fetching Data") { onNavigate(DataFetchingRoute) }
                DemoButton("Params") { onNavigate(ParamsRoute("tim")) }
                DemoButton("Show Toast") { toaster.show("Hello world!", "Description here") }
                DemoButton("Bottom Sheet") { showSheet = true }
            }

            if (signedIn) {
                Button(onClick = { scope.launch { onSignOut() } }) { Text("Sign Out") }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onNavigate(SignInRoute) }) { Text("Sign In") }
                    Button(onClick = { onNavigate(SignUpRoute) }) { Text("Sign Up") }
                }
            }
        }
    }

    if (showSheet) {
        val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
        ModalBottomSheet(onDismissRequest = { showSheet = false }, sheetState = sheetState) {
            Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                FilledTonalIconButton(
                    onClick = { scope.launch { sheetState.hide() }.invokeOnCompletion { showSheet = false } },
                    modifier = Modifier.size(64.dp),
                ) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Close sheet")
                }
            }
        }
    }
}

@Composable
private fun DemoButton(title: String, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(title) }
}

@Composable
private fun ThemeMenu(mode: ThemeMode, onChange: (ThemeMode) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) { Text("Theme: ${mode.label}") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ThemeMode.entries.forEach {
                DropdownMenuItem(text = { Text(it.label) }, onClick = { onChange(it); expanded = false })
            }
        }
    }
}
