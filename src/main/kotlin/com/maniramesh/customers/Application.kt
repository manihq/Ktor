package com.maniramesh.customers

import com.maniramesh.customers.customer.CustomerRepository
import com.maniramesh.customers.customer.CustomerService
import com.maniramesh.customers.customer.InMemoryCustomerRepository
import com.maniramesh.customers.plugins.configureMonitoring
import com.maniramesh.customers.plugins.configureRouting
import com.maniramesh.customers.plugins.configureSerialization
import com.maniramesh.customers.plugins.configureStatusPages
import com.maniramesh.customers.plugins.configureValidation
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0") { module() }
        .start(wait = true)
}

/**
 * Wires the app together. The repository is a parameter so tests can pass
 * their own instance instead of sharing global state.
 */
fun Application.module(repository: CustomerRepository = InMemoryCustomerRepository()) {
    val customerService = CustomerService(repository)

    configureMonitoring()
    configureSerialization()
    configureValidation()
    configureStatusPages()
    configureRouting(customerService)
}
