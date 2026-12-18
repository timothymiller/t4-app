package com.t4.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.t4.app.auth.AuthRepository
import com.t4.app.ui.HomeRoute
import com.t4.app.ui.components.LocalToaster
import com.t4.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/** [newPassword] = false requests a reset email; true sets the password after a recovery link. */
@Composable
fun PasswordResetScreen(auth: AuthRepository, newPassword: Boolean, nav: NavController) {
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    val field = rememberTextFieldState()
    val value = field.text.toString().trim()
    var working by remember { mutableStateOf(false) }

    ScreenScaffold("Password Reset", onBack = { nav.popBackStack() }) { padding ->
        Column(
            Modifier.padding(padding).padding(24.dp).widthIn(max = 420.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                if (newPassword) "Choose a new password" else "Reset your password",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                if (newPassword) "Enter the new password for your account."
                else "We’ll email you a link to set a new password.",
            )
            if (newPassword) {
                OutlinedSecureTextField(
                    state = field,
                    label = { Text("New password") },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                OutlinedTextField(
                    state = field,
                    label = { Text("Email") },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Button(
                onClick = {
                    working = true
                    scope.launch {
                        try {
                            if (newPassword) {
                                auth.updatePassword(value)
                                toaster.show("Password updated")
                            } else {
                                auth.sendPasswordReset(value)
                                toaster.show("Check your email", "A password reset link is on its way.")
                            }
                            nav.popBackStack(HomeRoute, inclusive = false)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            toaster.show(e, if (newPassword) "Password change failed" else "Password reset request failed")
                        } finally {
                            working = false
                        }
                    }
                },
                enabled = value.isNotBlank() && !working,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text(if (newPassword) "Update password" else "Send reset link")
            }
        }
    }
}
