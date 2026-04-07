# Geospatial Test - Person Management API

REST API for person management developed with Spring Boot as part of a technical evaluation.

## Technologies
- Java 17
- Spring Boot
- Maven
- JUnit 5
- Mockito
- MapStruct
- Lombok
- OpenAPI / Swagger

## Endpoints
- GET `/api/v1/person`
- GET `/api/v1/person/{id}`
- POST `/api/v1/person`
- PUT `/api/v1/person/{id}`
- PATCH `/api/v1/person/{id}`
- DELETE `/api/v1/person/{id}`
- GET `/api/v1/person/{id}/age`
- GET `/api/v1/person/{id}/salary`

## Running the application

```bash
mvn spring-boot:run
```

## Running tests

To run all unit tests, use:
```bash
mvn test
```

## API Documentation (Swagger)

After starting the application, the API documentation will be available at:

[Swagger UI](http://localhost:8080/swagger-ui/index.html)
