# Candidate Information Management API

A Spring Boot REST API for managing, searching, and filtering candidate records using PostgreSQL and Spring Data JPA.

## Tech Stack
- **Language:** Java (configured for Java 17+ in `pom.xml`)
- **Framework:** Spring Boot 4.2.1 (Web MVC, Data JPA, Validation)
- **Database:** PostgreSQL (running locally on port `5432`)
- **Testing:** JUnit 5, Mockito, Spring MockMvc

## Prerequisites
- JDK 17 or higher (tested with Java 25)
- Maven 3.8+
- PostgreSQL 17 (or compatible version)

## Setup & Configuration

1. **Create the PostgreSQL database:**
   ```sql
   CREATE DATABASE "candiInfo";

2.  Properties

   spring.application.name=candidate_information

spring.datasource.url=jdbc:postgresql://localhost:5432/candiInfo
spring.datasource.username=<your-postgres-username>
spring.datasource.password=<your-postgres-password>

spring.jpa.hibernate.ddl-auto=update

3. Run the Application
From the project root directory (where pom.xml is located), run:

Bash
mvn spring-boot:run

4. Run Automated Tests
Run all tests (Unit, Controller, Integration, and context load):

Bash
mvn test
Run only Unit & Controller tests (PostgreSQL does not need to be running):

Bash
mvn test -Dtest=CandidateServiceTest,CandidateControllerTest