package com.t4.app.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class TrpcClientTest {
    private val client = TrpcClient("http://localhost:8787", HttpClient(MockEngine { respond("") }))

    @Test fun decodesSuccessEnvelope() {
        val value = client.decode("""{"result":{"data":{"json":"Hello world!"}}}""", 200, String.serializer())
        assertEquals("Hello world!", value)
    }

    @Test fun decodesCars() {
        val body = """{"result":{"data":{"json":[{"id":"1","make":"Toyota","model":"Camry","year":2018,"color":"Silver","price":20000,"mileage":35000,"fuelType":"Gasoline","transmission":"Automatic"}]}}}"""
        val cars = client.decode(body, 200, ListSerializer(Car.serializer()))
        assertEquals(listOf("Camry"), cars.map { it.model })
    }

    @Test fun nullOutputDecodesAsNull() {
        assertNull(client.decode("""{"result":{"data":{"json":null}}}""", 200, SessionUser.serializer().nullable))
    }

    @Test fun voidOutput() {
        client.decode("""{"result":{"data":{"json":null,"meta":{"values":["undefined"]}}}}""", 200, Unit.serializer())
    }

    @Test fun decodesErrorEnvelope() {
        val body = """{"error":{"json":{"message":"Not authenticated","code":-32001,"data":{"code":"UNAUTHORIZED","httpStatus":401}}}}"""
        val e = assertThrows(TrpcException::class.java) { client.decode(body, 401, String.serializer()) }
        assertEquals("Not authenticated", e.message)
        assertEquals("UNAUTHORIZED", e.code)
        assertEquals(401, e.httpStatus)
    }

    @Test fun nonJsonErrorBecomesHttpError() {
        val e = assertThrows(TrpcException::class.java) { client.decode("Bad Gateway", 502, String.serializer()) }
        assertEquals("HTTP_ERROR", e.code)
        assertEquals(502, e.httpStatus)
    }

    @Test fun sendsEncodedInputAndBearerToken() = runTest {
        lateinit var seen: HttpRequestData
        val engine = MockEngine { request ->
            seen = request
            respond(
                """{"result":{"data":{"json":"ok"}}}""",
                HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val authed = TrpcClient("http://localhost:8787/", HttpClient(engine)) { "abc" }
        val result: String = authed.query("hello.world", "a&b=c")
        assertEquals("ok", result)
        assertEquals("""{"json":"a&b=c"}""", seen.url.parameters["input"])
        assertEquals("/trpc/hello.world", seen.url.encodedPath)
        assertEquals("Bearer abc", seen.headers[HttpHeaders.Authorization])
    }
}



