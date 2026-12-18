package com.t4.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.t4.app.R
import com.t4.app.auth.AuthRepository
import com.t4.app.auth.OAuth
import com.t4.app.ui.HomeRoute
import com.t4.app.ui.PasswordResetRoute
import com.t4.app.ui.SignInRoute
import com.t4.app.ui.SignUpRoute
import com.t4.app.ui.components.LocalToaster
import com.t4.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

@Composable
fun AuthScreen(auth: AuthRepository, signUp: Boolean, signedIn: Boolean, nav: NavController) {
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    val emailState = rememberTextFieldState()
    val passwordState = rememberTextFieldState()
    val email = emailState.text.toString().trim()
    val password = passwordState.text.toString()
    var working by remember { mutableStateOf(false) }

    LaunchedEffect(signedIn) {
        if (signedIn) nav.popBackStack(HomeRoute, inclusive = false)
    }

    fun perform(failure: String, block: suspend () -> Unit) {
        working = true
        scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                toaster.show(e, failure)
            } finally {
                working = false
            }
        }
    }

    ScreenScaffold(if (signUp) "Sign Up" else "Sign In", onBack = { nav.popBackStack() }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                if (signUp) "Create your account" else "Sign in to your account",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OAuth.entries.forEach { provider ->
                    OutlinedButton(
                        onClick = { perform("${provider.label} sign in failed") { auth.signIn(provider) } },
                        modifier = Modifier.weight(1f),
                    ) {
                        Image(
                            painterResource(provider.icon),
                            contentDescription = "Continue with ${provider.label}",
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider(Modifier.weight(1f))
                Text("or", style = MaterialTheme.typography.bodySmall)
                HorizontalDivider(Modifier.weight(1f))
            }
            OutlinedTextField(
                state = emailState,
                label = { Text("Email") },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.EmailAddress },
            )
            OutlinedSecureTextField(
                state = passwordState,
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth().semantics {
                    contentType = if (signUp) ContentType.NewPassword else ContentType.Password
                },
            )
            Button(
                onClick = {
                    if (signUp) {
                        perform("Sign up failed") {
                            if (auth.signUp(email, password)) {
                                toaster.show("Email Confirmation", "Check your email")
                                nav.popBackStack(HomeRoute, inclusive = false)
                            }
                        }
                    } else {
                        perform("Sign in failed") { auth.signIn(email, password) }
                    }
                },
                enabled = email.isNotBlank() && password.isNotEmpty() && !working,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text(if (signUp) "Sign up" else "Sign in")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (signUp) "Already have an account?" else "Don’t have an account?",
                    style = MaterialTheme.typography.bodySmall,
                )
                TextButton(onClick = {
                    nav.navigate(if (signUp) SignInRoute else SignUpRoute) {
                        popUpTo(if (signUp) SignUpRoute else SignInRoute) { inclusive = true }
                    }
                }) { Text(if (signUp) "Sign in" else "Sign up", fontWeight = FontWeight.Bold) }
            }
            if (!signUp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Forgot your password?", style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { nav.navigate(PasswordResetRoute) }) {
                        Text("Reset it", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private val OAuth.icon: Int
    get() = when (this) {
        OAuth.Google -> R.drawable.google_logo
        OAuth.Apple -> R.drawable.apple_logo
        OAuth.Discord -> R.drawable.discord_logo
    }
