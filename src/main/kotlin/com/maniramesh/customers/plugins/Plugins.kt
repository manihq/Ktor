package com.maniramesh.customers.plugins

import com.maniramesh.customers.customer.CustomerService
import com.maniramesh.customers.customer.customerRoutes
import com.maniramesh.customers.customer.customerValidation
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.requestvalidation.RequestValidation
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import org.slf4j.event.Level

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            },
        )
    }
}

fun Application.configureValidation() {
    install(RequestValidation) {
        customerValidation()
    }
}

fun Application.configureMonitoring() {
    install(CallLogging) {
        level = Level.INFO
        format { call -> "${call.request.httpMethod.value} ${call.request.path()} -> ${call.response.status()}" }
    }
}

fun Application.configureRouting(customerService: CustomerService) {
    routing {
        get("/health") {
            call.respond(HttpStatusCode.OK, mapOf("status" to "up"))
        }
        customerRoutes(customerService)
    }
}
