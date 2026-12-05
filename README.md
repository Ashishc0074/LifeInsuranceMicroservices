# LifeInsuranceMicroservices

Starter Maven multi-module project for a Java 8 / Spring Boot life-insurance microservices practice application.

## Included applications

| Application | Port |
|---|---:|
| Eureka Server | 8761 |
| API Gateway | 8080 |
| Customer Service | 8081 |
| Policy Service | 8082 |
| Premium Service | 8083 |
| Payment Service | 8084 |
| Claims Service | 8085 |

## Prerequisites

- JDK 8
- Maven 3.6+
- MySQL 8.x

This starter uses Spring Boot 2.7.18 and Spring Cloud 2021.0.9, which are suitable for Java 8.

## Before running

1. Open each service's `src/main/resources/application.properties`.
2. Replace `CHANGE_ME` with your local MySQL password.
3. Ensure MySQL is running.
4. Open a terminal in the root `LifeInsuranceMicroservices` folder.

## Build all modules

```bash
mvn clean install
```

## Start services (in separate terminals, from the project root)

```bash
mvn -pl eureka-server spring-boot:run
mvn -pl api-gateway spring-boot:run
mvn -pl customer-service spring-boot:run
mvn -pl policy-service spring-boot:run
mvn -pl premium-service spring-boot:run
mvn -pl payment-service spring-boot:run
mvn -pl claims-service spring-boot:run
```

Start Eureka first, then the other applications. Eureka dashboard:
http://localhost:8761

Gateway:
http://localhost:8080

## Notes

- This is the project structure and application bootstrap skeleton, not the completed business application.
- Empty package folders contain `.gitkeep` files so they appear after extraction.
- MySQL database names are created automatically if the configured MySQL user has permission.
- Change the sample database password before running.
- API Gateway has discovery-based routing enabled. Feign clients and business endpoints will be implemented in the next development steps.
