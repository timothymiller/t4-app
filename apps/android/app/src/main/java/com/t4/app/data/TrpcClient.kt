package com.t4.app.data

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.serializer

/** Error returned by a tRPC procedure, decoded from `{"error":{"json":{...}}}`. */
class TrpcException(
    message: String,
    /** tRPC error code, e.g. `UNAUTHORIZED`, `NOT_FOUND`, `INTERNAL_SERVER_ERROR`. */
    val code: String,
    val httpStatus: Int,
) : Exception(message) {
    val isUnauthorized: Boolean get() = code == "UNAUTHORIZED"
}

/**
 * Minimal client for the tRPC v10 HTTP wire format served by `packages/api`
 * (no batching, superjson transformer with plain JSON values).
 *
 * - Query:    `GET  {base}/trpc/{path}?input={"json":<input>}`
 * - Mutation: `POST {base}/trpc/{path}` with body `{"json":<input>}`
 * - Success:  `{"result":{"data":{"json":<output>}}}`
 * - Failure:  `{"error":{"json":{"message":..., "data":{"code":..., "httpStatus":...}}}}`
 */
class TrpcClient(
    private val baseUrl: String,
    private val http: HttpClient,
    private val accessToken: suspend () -> String? = { null },
) {
    val json = Json { ignoreUnknownKeys = true }

    suspend inline fun <reified O> query(path: String): O =
        query(path, null, serializer<O>())

    suspend inline fun <reified I, reified O> query(path: String, input: I): O =
        query(path, json.encodeToJsonElement(serializer<I>(), input), serializer<O>())

    suspend inline fun <reified I, reified O> mutation(path: String, input: I): O =
        mutation(path, json.encodeToJsonElement(serializer<I>(), input), serializer<O>())

    suspend fun <O> query(path: String, input: JsonElement?, output: DeserializationStrategy<O>): O {
        val response = http.get(endpoint(path)) {
            authorize()
            if (input != null) url.parameters.append("input", wrap(input).toString())
        }
        return decode(response.bodyAsText(), response.status.value, output)
    }

    suspend fun <O> mutation(path: String, input: JsonElement, output: DeserializationStrategy<O>): O {
        val response: HttpResponse = http.post(endpoint(path)) {
            authorize()
            contentType(ContentType.Application.Json)
            setBody(wrap(input).toString())
        }
        return decode(response.bodyAsText(), response.status.value, output)
    }

    fun endpoint(path: String) = baseUrl.trimEnd('/') + "/trpc/" + path

    private suspend fun io.ktor.client.request.HttpRequestBuilder.authorize() {
        header(HttpHeaders.Accept, "application/json")
        accessToken()?.let { header(HttpHeaders.Authorization, "Bearer $it") }
    }

    private fun wrap(input: JsonElement) = buildJsonObject { put("json", input) }

    fun <O> decode(body: String, status: Int, output: DeserializationStrategy<O>): O {
        val root = try {
            json.parseToJsonElement(body).jsonObject
        } catch (e: SerializationException) {
            if (!HttpStatusCodeOk(status)) throw TrpcException("Request failed (HTTP $status)", "HTTP_ERROR", status)
            throw e
        } catch (e: IllegalArgumentException) {
            if (!HttpStatusCodeOk(status)) throw TrpcException("Request failed (HTTP $status)", "HTTP_ERROR", status)
            throw e
        }

        (root["error"] as? JsonObject)?.get("json")?.jsonObject?.let { failure ->
            val data = failure["data"] as? JsonObject
            throw TrpcException(
                message = failure["message"]?.jsonPrimitive?.content ?: "Unknown error",
                code = data?.get("code")?.jsonPrimitive?.content ?: "UNKNOWN",
                httpStatus = data?.get("httpStatus")?.jsonPrimitive?.intOrNull ?: status,
            )
        }

        val value = (root["result"] as? JsonObject)
            ?.get("data")?.jsonObject
            ?.get("json") ?: JsonNull

        // `undefined` output (void procedures) arrives as null/missing.
        @Suppress("UNCHECKED_CAST")
        if (value is JsonNull && output == Unit.serializer()) return Unit as O
        if (value is JsonNull && !output.descriptor.isNullable) {
            throw TrpcException("Empty response", "PARSE_ERROR", status)
        }
        return json.decodeFromJsonElement(output, value)
    }

    @Suppress("FunctionName")
    private fun HttpStatusCodeOk(status: Int) = status in 200..299
}
