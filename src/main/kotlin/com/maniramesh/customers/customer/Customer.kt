package com.maniramesh.customers.customer

import kotlinx.serialization.Serializable

@Serializable
data class Customer(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
)

/** Body of POST and PUT requests. The id comes from the URL or is generated. */
@Serializable
data class CustomerRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
)

@Serializable
data class ErrorResponse(val message: String)
