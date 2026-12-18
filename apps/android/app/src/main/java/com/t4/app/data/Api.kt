package com.t4.app.data

/**
 * Typed wrappers for the procedures in packages/api/src/router.ts.
 * Keep these in sync when routes change; procedure paths are `router.procedure`.
 */
class Api(private val client: TrpcClient) {
    suspend fun helloWorld(name: String): String = client.query("hello.world", name)
    suspend fun secretMessage(): String = client.query("auth.secretMessage")
    suspend fun session(): SessionUser? = client.query("auth.getSession")
    suspend fun cars(): List<Car> = client.query("car.all")
}
