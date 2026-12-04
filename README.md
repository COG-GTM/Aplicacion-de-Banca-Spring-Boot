# Banking Application using Java 11, Spring Boot, Spring Security and H2 DB

RESTful API to simulate simple banking operations. 

## Requirements

*	CRUD operations for customers and accounts.
*	Support deposits and withdrawals on accounts.
*	Internal transfer support (i.e. a customer may transfer funds from one account to another).


## Getting Started

1. Checkout the project from GitHub

```
git clone https://github.com/COG-GTM/Aplicacion-de-Banca-Spring-Boot
cd Aplicacion-de-Banca-Spring-Boot

```
2. Enable Lombok support on your IDE

Refer to the following link for instructions:

```
https://projectlombok.org/setup/eclipse

```
3. Open IDE of your choice and Import as existing maven project in your workspace

```
- Import existing maven project
- Run mvn clean install
- If using STS, Run As Spring Boot App

```

To build and run from a terminal instead (Maven 3.6.3+ on your `PATH`, and Java 11 to 21; if
`JAVA_HOME` is set, Maven uses it instead of the `java` on your `PATH`, so point it at that JDK),
from the project root:

```bash
mvn clean install
mvn spring-boot:run
```

or run the packaged jar: `java -jar target/bank-app-1.0.0.jar`

4. Default port for the api is 8989, with context path `/bank-api`
   (so every URL starts with `http://localhost:8989/bank-api`)


### Prerequisites

* Java 11 (LTS) - OpenJDK 11 to 21, the range Spring Boot 2.7 supports (JDK 23 and later
  fail to compile: Lombok's annotation processing is off by default there)
* Spring Tool Suite 4 or similar IDE
* [Maven](https://maven.apache.org/) 3.6.3 or later - Dependency Management

### Maven Dependencies

```
spring-boot-starter-actuator
spring-boot-starter-data-jpa
spring-boot-starter-security
spring-boot-starter-web
spring-boot-devtools
h2 - Inmemory database
lombok - to reduce boilerplate code
springdoc-openapi-ui - API documentation (OpenAPI 3.0)
spring-boot-starter-test
spring-security-test

```

## API Documentation

Please find the Rest API documentation (OpenAPI 3.0) in the below url

```
http://localhost:8989/bank-api/swagger-ui.html

```

## H2 In-Memory Database

The database name is generated at each startup, so `jdbc:h2:mem:testdb` will not find the
application's tables. Copy the JDBC URL from the startup log line
`H2 console available at '/h2-console'. Database available at 'jdbc:h2:mem:<generated-id>'`,
paste it into the console's JDBC URL field, and log in with user name `sa` and an empty password.
If you intend to use a fixed or custom database name, define datasource properties
(for example `spring.datasource.url`) in application.yml

```
http://localhost:8989/bank-api/h2-console/

```

## Testing the Bank APP Rest Api

1. Please use the Swagger url to perform CRUD operations. 

2. Browse to <project-root>/src/test/resources to find sample requests to add customer and accounts.


## Migration Notes

This application has been migrated from Java 8 to Java 11 (LTS). See `MIGRATION_NOTES.md` for detailed information about the migration process and changes made.

## Authors

* **Shyam Bathina**

