# Customer Service (Ktor)

[![Build](https://github.com/ManiRamesh18/Ktor/actions/workflows/build.yml/badge.svg)](https://github.com/ManiRamesh18/Ktor/actions/workflows/build.yml)

A small REST API for managing customers, written in Kotlin with [Ktor 3](https://ktor.io). It's a compact example of how I like to structure a Ktor service: thin routes, rules in a service layer, storage behind an interface, and errors handled in one place.

## Endpoints

| Method | Path | Success | Errors |
|---|---|---|---|
| `GET` | `/customers` | `200` list | |
| `GET` | `/customers/{id}` | `200` customer | `404` |
| `POST` | `/customers` | `201` + `Location` header | `400` invalid, `409` email taken |
| `PUT` | `/customers/{id}` | `200` customer | `400`, `404`, `409` |
| `DELETE` | `/customers/{id}` | `204` | `404` |
| `GET` | `/health` | `200` | |

Request body for `POST` and `PUT`:

```json
{ "firstName": "Arun", "lastName": "Kumar", "email": "arun@example.com" }
```

Errors always come back in the same shape:

```json
{ "message": "A customer with email arun@example.com already exists" }
```

## Running

```bash
./gradlew run                # starts on http://localhost:8080 (set PORT to change it)
./gradlew test               # route tests with Ktor's test host
./gradlew buildFatJar        # self-contained jar in build/libs
```

[`CustomerTest.http`](CustomerTest.http) walks through the full create → read → update → delete flow and runs directly from IntelliJ.

## Structure

```
src/main/kotlin/com/maniramesh/customers/
├── Application.kt          entry point, wires dependencies
├── customer/
│   ├── Customer.kt         models and DTOs
│   ├── CustomerRepository  storage interface + thread-safe in-memory version
│   ├── CustomerService     business rules (unique email, not-found)
│   ├── CustomerRoutes      HTTP mapping only
│   └── CustomerValidation  request validation
└── plugins/
    ├── Plugins.kt          serialization, validation, logging, routing
    └── StatusPages.kt      exception → JSON error mapping
```

Some choices worth calling out:

- **Routes don't decide outcomes.** They parse the request, call the service and respond. The service throws `NotFoundException` or `ConflictException`, and `StatusPages` maps those to status codes, so every endpoint reports errors the same way.
- **The repository is injected** into `Application.module()`. Each test gets a fresh app with its own data, and swapping in a database means writing one class.
- **Concurrency.** Ktor serves requests in parallel, so the in-memory store is a `ConcurrentHashMap`, not a `MutableList`.
- **Validation** uses Ktor's `RequestValidation` plugin and reports every problem at once instead of stopping at the first.

## License

MIT
