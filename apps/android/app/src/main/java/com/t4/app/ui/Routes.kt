package com.t4.app.ui

import android.net.Uri
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object DataFetchingRoute
@Serializable data object VirtualizedListRoute
@Serializable data class ParamsRoute(val id: String)
@Serializable data object SignInRoute
@Serializable data object SignUpRoute
@Serializable data object PasswordResetRoute
@Serializable data object UpdatePasswordRoute

/** Maps non-auth deep links such as `t4://params/tim` to a route. */
fun routeFor(uri: Uri): Any? {
    if (uri.scheme != "t4") return null
    val parts = listOfNotNull(uri.host) + uri.pathSegments
    return when (parts.firstOrNull()) {
        "params" -> parts.getOrNull(1)?.let(::ParamsRoute)
        "data-fetching" -> DataFetchingRoute
        "virtualized-list" -> VirtualizedListRoute
        "sign-in" -> SignInRoute
        "sign-up" -> SignUpRoute
        else -> null
    }
}
