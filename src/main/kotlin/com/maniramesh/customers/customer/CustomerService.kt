package com.maniramesh.customers.customer

import io.ktor.server.plugins.NotFoundException
import java.util.UUID

class ConflictException(message: String) : RuntimeException(message)

/**
 * Business rules live here rather than in the routes, so they can be tested
 * without HTTP and reused if another transport (gRPC, a queue consumer) is added.
 */
class CustomerService(
    private val repository: CustomerRepository,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {

    fun list(): List<Customer> = repository.all()

    fun get(id: String): Customer =
        repository.find(id) ?: throw NotFoundException("Customer $id not found")

    fun create(request: CustomerRequest): Customer {
        ensureEmailIsFree(request.email, exceptId = null)
        return repository.save(request.toCustomer(newId()))
    }

    fun update(id: String, request: CustomerRequest): Customer {
        get(id)
        ensureEmailIsFree(request.email, exceptId = id)
        return repository.save(request.toCustomer(id))
    }

    fun delete(id: String) {
        if (!repository.delete(id)) throw NotFoundException("Customer $id not found")
    }

    private fun ensureEmailIsFree(email: String, exceptId: String?) {
        val owner = repository.findByEmail(email.trim())
        if (owner != null && owner.id != exceptId) {
            throw ConflictException("A customer with email $email already exists")
        }
    }

    private fun CustomerRequest.toCustomer(id: String) = Customer(
        id = id,
        firstName = firstName.trim(),
        lastName = lastName.trim(),
        email = email.trim().lowercase(),
    )
}
