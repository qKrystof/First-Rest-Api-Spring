# First-Rest-Api-Spring

Products REST API (exercise 16, tasks 2.A - 2.H). Spring Boot 3.0.13, springdoc 2.0.0, H2, Maven. Use JDK 17-21.

## Running

In IntelliJ: open this folder, let Maven load, run `FirstRestApiSpringApplication`.
From a terminal with Maven installed: `mvn spring-boot:run` (tests: `mvn test`).

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- API docs as JSON: http://localhost:8080/v3/api-docs
- H2 console: http://localhost:8080/console (JDBC URL `jdbc:h2:mem:testdb`, user `sa`, empty password)

## Endpoints

| Method | Path | Body | Success |
|---|---|---|---|
| POST | `/api/v1/products` | `{"name":"First product"}` | 201 |
| GET | `/api/v1/products` | - | 200 |
| GET | `/api/v1/products/{id}` | - | 200 |
| PUT | `/api/v1/products/{id}` | `{"name":"New name"}` | 200 |
| DELETE | `/api/v1/products/{id}` | - | 204 |

An unknown `{id}` gives 404 and `{"message":"Product with 999 not found"}`.

## How a request is processed

1. `ProductController` receives the HTTP request; Jackson turns the JSON body into a `ProductRequest`.
2. `ProductService` uses `ProductMapper` to turn it into a `Product` entity.
3. `ProductRepository` saves it to H2 through Hibernate, which generates the id.
4. The entity is mapped to a `ProductResponse` and returned as JSON with a status code.
5. If a product does not exist, the service throws `ProductNotFoundException` and
   `ProductExceptionAdvisor` turns it into a 404 response.

## Question from task 2.G

**Why does `ProductService` work although `ProductRepository` is empty?**

`ProductRepository` extends `JpaRepository<Product, Long>`, so it inherits the declarations of `save`, `findById`,
`findAll` and `deleteById`. That is why the code compiles. At startup Spring Data JPA finds the interface and
creates a proxy object that implements it, delegating these methods to its ready-made class `SimpleJpaRepository`,
which uses the JPA `EntityManager` (Hibernate). Spring injects that proxy into `ProductService`.
