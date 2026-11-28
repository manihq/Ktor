package com.maniramesh.customers.customer

import java.util.concurrent.ConcurrentHashMap

/**
 * Storage for customers. The in-memory version is enough for this sample;
 * a database-backed one (Exposed, jOOQ...) would implement the same interface.
 */
interface CustomerRepository {
    fun all(): List<Customer>
    fun find(id: String): Customer?
    fun findByEmail(email: String): Customer?
    fun save(customer: Customer): Customer
    fun delete(id: String): Boolean
}

class InMemoryCustomerRepository : CustomerRepository {

    // Ktor handles requests concurrently, so a plain MutableList isn't safe here.
    private val customers = ConcurrentHashMap<String, Customer>()

    override fun all(): List<Customer> = customers.values.sortedBy { it.lastName.lowercase() }

    override fun find(id: String): Customer? = customers[id]

    override fun findByEmail(email: String): Customer? =
        customers.values.firstOrNull { it.email.equals(email, ignoreCase = true) }

    override fun save(customer: Customer): Customer {
        customers[customer.id] = customer
        return customer
    }

    override fun delete(id: String): Boolean = customers.remove(id) != null
}
