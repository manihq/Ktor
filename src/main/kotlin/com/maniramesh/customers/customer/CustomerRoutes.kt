package com.maniramesh.customers.customer

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.customerRoutes(service: CustomerService) {
    route("/customers") {
        get {
            call.respond(service.list())
        }

        post {
            val customer = service.create(call.receive<CustomerRequest>())
            call.response.header(HttpHeaders.Location, "/customers/${customer.id}")
            call.respond(HttpStatusCode.Created, customer)
        }

        route("/{id}") {
            get {
                call.respond(service.get(call.parameters["id"]!!))
            }

            put {
                val updated = service.update(call.parameters["id"]!!, call.receive<CustomerRequest>())
                call.respond(updated)
            }

            delete {
                service.delete(call.parameters["id"]!!)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
