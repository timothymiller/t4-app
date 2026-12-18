package com.t4.app

import android.app.Application
import com.t4.app.auth.AuthRepository
import com.t4.app.data.Api
import com.t4.app.data.TrpcClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

/** Process-wide dependencies. Small enough that a DI framework is not worth it yet. */
class T4Application : Application() {
    val auth by lazy { AuthRepository(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY) }
    val api by lazy {
        Api(TrpcClient(BuildConfig.API_URL, HttpClient(OkHttp)) { auth.accessToken() })
    }
}
