package com.t4.app.ui.components

import kotlin.coroutines.cancellation.CancellationException

sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Loaded<T>(val value: T) : LoadState<T>
    data class Failed(val message: String) : LoadState<Nothing>

    companion object {
        /** Runs [block] and captures its outcome, like the `match(query)` patterns in the Expo app. */
        suspend fun <T> run(block: suspend () -> T): LoadState<T> = try {
            Loaded(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Failed(e.message ?: e.toString())
        }
    }
}
