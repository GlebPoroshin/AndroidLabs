package com.rut.mobile.lordoftherings.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class OneApiHttpClientFactory(
    private val baseUrl: String,
    private val token: String,
) {
    fun create(): HttpClient =
        HttpClient(OkHttp) {
            expectSuccess = false

            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                    },
                )
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 15_000
                socketTimeoutMillis = 30_000
            }

            install(HttpRequestRetry) {
                maxRetries = 2
                exponentialDelay()
                retryIf { _, response ->
                    response.status.value in 500..599 || response.status.value == 429
                }
            }

            install(Logging) {
                level = LogLevel.INFO
            }

            defaultRequest {
                url {
                    takeFrom(baseUrl)
                }
                header("Authorization", "Bearer $token")
                contentType(ContentType.Application.Json)
            }
        }
}
