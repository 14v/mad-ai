package com.example.madai.core.network.ktor

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

class KtorBreezeNetworkTest {

    private val requests = mutableListOf<HttpRequestData>()

    private fun network(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        KtorBreezeNetwork(
            createHttpClient(
                engine = MockEngine { request ->
                    requests += request
                    handler(request)
                },
                json = BreezeJson,
            ),
        )

    private fun MockRequestHandleScope.respondJson(fileName: String) = respond(
        content = javaClass.classLoader!!.getResource(fileName)!!.readText(),
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )

    @Test
    fun `searchCities parses results and sends query parameters`() = runTest {
        val cities = network { respondJson("geocoding_berlin.json") }.searchCities("Berlin", count = 3)

        assertEquals(3, cities.size)
        with(cities.first()) {
            assertEquals(2950159, id)
            assertEquals("Berlin", name)
            assertEquals("DE", countryCode)
            assertEquals("State of Berlin", admin1)
            assertEquals("Europe/Berlin", timezone)
        }
        val url = requests.single().url
        assertEquals("geocoding-api.open-meteo.com", url.host)
        assertEquals("Berlin", url.parameters["name"])
        assertEquals("3", url.parameters["count"])
    }

    @Test
    fun `searchCities returns empty list when API omits results`() = runTest {
        val cities = network {
            respond("""{"generationtime_ms":0.08}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }.searchCities("zzxxqqk")

        assertTrue(cities.isEmpty())
    }

    @Test
    fun `getForecast parses column-oriented hourly and daily blocks`() = runTest {
        val forecast = network { respondJson("forecast_berlin.json") }.getForecast(52.52, 13.41)

        assertEquals("Europe/Berlin", forecast.timezone)
        assertEquals(LocalDateTime(2026, 11, 7, 18, 30), forecast.current.time)
        assertEquals(3.5, forecast.current.temperature)
        assertEquals(3, forecast.hourly.time.size)
        assertNull(forecast.hourly.precipitationProbability[2])
        assertEquals(LocalDate(2026, 11, 7), forecast.daily.time.first())
        assertEquals(LocalDateTime(2026, 11, 7, 7, 13), forecast.daily.sunrise.first())

        val url = requests.single().url
        assertEquals("auto", url.parameters["timezone"])
        assertTrue(url.parameters["hourly"]!!.contains("weather_code"))
    }

    @Test
    fun `client errors are surfaced as exceptions`() = runTest {
        assertFailsWith<ClientRequestException> {
            network { respond("""{"error":true}""", HttpStatusCode.BadRequest) }.getForecast(0.0, 0.0)
        }
    }
}
