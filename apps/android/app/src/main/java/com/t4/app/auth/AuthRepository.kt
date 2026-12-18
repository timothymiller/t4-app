package com.t4.app.auth

import android.content.Intent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.auth.providers.OAuthProvider
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.createSupabaseClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class AuthNotConfiguredException : IllegalStateException(
    "Supabase is not configured. Set T4_SUPABASE_URL and T4_SUPABASE_ANON_KEY in local.properties.",
)

enum class OAuth(val provider: OAuthProvider, val label: String) {
    Google(io.github.jan.supabase.auth.providers.Google, "Google"),
    Apple(io.github.jan.supabase.auth.providers.Apple, "Apple"),
    Discord(io.github.jan.supabase.auth.providers.Discord, "Discord"),
}

/**
 * Owns the Supabase client. The API verifies the Supabase access token (HS256 JWT),
 * so [accessToken] feeds the tRPC client.
 */
class AuthRepository(url: String, anonKey: String) {
    private val client: SupabaseClient? =
        if (url.isNotBlank() && anonKey.isNotBlank()) {
            createSupabaseClient(url, anonKey) {
                install(Auth) {
                    scheme = SCHEME
                    host = CALLBACK_HOST
                    flowType = FlowType.PKCE
                }
            }
        } else {
            null
        }

    val isConfigured: Boolean get() = client != null

    val user: Flow<UserInfo?> = client?.auth?.sessionStatus?.map {
        (it as? SessionStatus.Authenticated)?.session?.user
    } ?: flowOf(null)

    suspend fun accessToken(): String? = client?.auth?.currentAccessTokenOrNull()

    suspend fun signIn(email: String, password: String) {
        require().auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    /** Returns `true` when the user must confirm their email before a session exists. */
    suspend fun signUp(email: String, password: String): Boolean {
        val auth = require().auth
        auth.signUpWith(Email, redirectUrl = "$SCHEME://$CALLBACK_HOST") {
            this.email = email
            this.password = password
        }
        return auth.currentSessionOrNull() == null
    }

    /** Opens the provider in a Custom Tab; the session arrives via [handleDeeplink]. */
    suspend fun signIn(oauth: OAuth) {
        require().auth.signInWith(oauth.provider, redirectUrl = "$SCHEME://$CALLBACK_HOST")
    }

    suspend fun sendPasswordReset(email: String) {
        require().auth.resetPasswordForEmail(email, redirectUrl = "$SCHEME://$RESET_HOST")
    }

    suspend fun updatePassword(password: String) {
        require().auth.updateUser { this.password = password }
    }

    suspend fun signOut() {
        client?.auth?.signOut()
    }

    /**
     * Handles `t4://auth-callback?code=...` (sign-in) and `t4://password-reset?code=...` (recovery).
     * Calls [onRecovery] once a recovery session is ready. Returns `true` if the intent was an auth link.
     */
    suspend fun handleDeeplink(intent: Intent, onRecovery: () -> Unit): Boolean {
        val client = client ?: return false
        val data = intent.data ?: return false
        if (data.scheme != SCHEME) return false
        return when (data.host) {
            CALLBACK_HOST -> {
                client.handleDeeplinks(intent)
                true
            }
            RESET_HOST -> {
                val code = data.getQueryParameter("code") ?: return true
                runCatching { client.auth.exchangeCodeForSession(code) }.onSuccess { onRecovery() }
                true
            }
            else -> false
        }
    }

    private fun require(): SupabaseClient = client ?: throw AuthNotConfiguredException()

    companion object {
        const val SCHEME = "t4"
        const val CALLBACK_HOST = "auth-callback"
        const val RESET_HOST = "password-reset"
    }
}
