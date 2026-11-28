package com.maniramesh.customers

import com.maniramesh.customers.customer.Customer
import com.maniramesh.customers.customer.CustomerRequest
import com.maniramesh.customers.customer.ErrorResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CustomerRoutesTest {

    private val arun = CustomerRequest(firstName = "Arun", lastName = "Kumar", email = "arun@example.com")

    @Test
    fun `health check responds`() = withApp { client ->
        assertEquals(HttpStatusCode.OK, client.get("/health").status)
    }

    @Test
    fun `list is empty at first`() = withApp { client ->
        val response = client.get("/customers")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(emptyList(), response.body<List<Customer>>())
    }

    @Test
    fun `create returns 201 with the new customer and its location`() = withApp { client ->
        val response = client.create(arun)
        val created = response.body<Customer>()

        assertEquals(HttpStatusCode.Created, response.status)
        assertEquals("/customers/${created.id}", response.headers[HttpHeaders.Location])
        assertEquals("Arun", created.firstName)
        assertTrue(created.id.isNotBlank())
    }

    @Test
    fun `created customer can be fetched by id`() = withApp { client ->
        val created = client.create(arun).body<Customer>()

        val fetched = client.get("/customers/${created.id}")

        assertEquals(HttpStatusCode.OK, fetched.status)
        assertEquals(created, fetched.body<Customer>())
    }

    @Test
    fun `update replaces the customer`() = withApp { client ->
        val created = client.create(arun).body<Customer>()

        val response = client.put("/customers/${created.id}") {
            contentType(ContentType.Application.Json)
            setBody(arun.copy(lastName = "Raj"))
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Raj", response.body<Customer>().lastName)
    }

    @Test
    fun `delete removes the customer`() = withApp { client ->
        val created = client.create(arun).body<Customer>()

        assertEquals(HttpStatusCode.NoContent, client.delete("/customers/${created.id}").status)
        assertEquals(HttpStatusCode.NotFound, client.get("/customers/${created.id}").status)
    }

    @Test
    fun `unknown id returns 404`() = withApp { client ->
        val response = client.get("/customers/missing")

        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals("Customer missing not found", response.body<ErrorResponse>().message)
        assertEquals(HttpStatusCode.NotFound, client.delete("/customers/missing").status)
    }

    @Test
    fun `invalid input returns 400 with the reasons`() = withApp { client ->
        val response = client.create(CustomerRequest(firstName = "", lastName = "Kumar", email = "not-an-email"))

        assertEquals(HttpStatusCode.BadRequest, response.status)
        val message = response.body<ErrorResponse>().message
        assertTrue("firstName is required" in message, message)
        assertTrue("email is not valid" in message, message)
    }

    @Test
    fun `duplicate email returns 409`() = withApp { client ->
        client.create(arun)

        val response = client.create(arun.copy(firstName = "Another", email = "ARUN@example.com"))

        assertEquals(HttpStatusCode.Conflict, response.status)
    }

    @Test
    fun `malformed json returns 400`() = withApp { client ->
        val response = client.post("/customers") {
            contentType(ContentType.Application.Json)
            setBody("{ not json")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    private fun withApp(block: suspend ApplicationTestBuilder.(HttpClient) -> Unit) = testApplication {
        application { module() }
        val client = createClient { install(ContentNegotiation) { json() } }
        block(client)
    }

    private suspend fun HttpClient.create(request: CustomerRequest): HttpResponse = post("/customers") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }
}
