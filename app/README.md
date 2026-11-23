# J2J+ online shop basic solution

## General Notes
Contains a basic solution for the J2J+ online shop with some specifications from the J2J+ backend trainee program.
The solution is based on Joshua Feld's solution and simplified to fit the needs of the DevOps trainee program.

## Requirements

- Java 25
- Maven

## Configuration

The following variables need to be set to run the application. Use the `.env.example` file as a template.

- `DATABASE_URL`
- `DATABASE_USERNAME`
- `DATABASE_PASSWORD`

## API Documentation

When the application is running, the OpenAPI documentation is available at:

- `http://localhost:8080/swagger-ui.html`

## Build

Create the application artifact with:

```bash
mvn package
```
