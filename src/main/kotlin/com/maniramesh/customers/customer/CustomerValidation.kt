package com.maniramesh.customers.customer

import io.ktor.server.plugins.requestvalidation.RequestValidationConfig
import io.ktor.server.plugins.requestvalidation.ValidationResult

private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
private const val MAX_NAME_LENGTH = 100

fun RequestValidationConfig.customerValidation() {
    validate<CustomerRequest> { request ->
        val problems = buildList {
            if (request.firstName.isBlank()) add("firstName is required")
            if (request.lastName.isBlank()) add("lastName is required")
            if (request.firstName.length > MAX_NAME_LENGTH || request.lastName.length > MAX_NAME_LENGTH) {
                add("names must be at most $MAX_NAME_LENGTH characters")
            }
            if (!EMAIL.matches(request.email.trim())) add("email is not valid")
        }
        if (problems.isEmpty()) ValidationResult.Valid else ValidationResult.Invalid(problems)
    }
}
