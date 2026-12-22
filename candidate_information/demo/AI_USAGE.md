# AI Usage Document

## 1. Where I Used AI
- **Automated Testing:** Generating and updating `CandidateServiceTest`, `CandidateControllerTest`, and `CandidateIntegrationTest` after refactoring the entity, service, and controller.
- **Debugging & Troubleshooting:** Diagnosing compilation errors (missing AssertJ `assertThat`), understanding Mockito/JDK dynamic agent warnings, and verifying Maven test output.
- **Documentation:** Structuring the `README.md`, technical design document, and scalability plan based on the implemented codebase.

## 2. How I Used AI
- Provided the exact current source files (`Candidate.java`, `CandidateRequest.java`, `CandidateService.java`, `CandidateController.java`, `pom.xml`) and terminal logs as context so the generated code matched my package structure, field names, and endpoints.
- Iterated step-by-step: unit tests first, then controller tests, then end-to-end PostgreSQL integration tests.

## 3. How I Validated AI Output
- Verified every test class in my local environment using Maven (`mvn test`, `mvn test -Dtest=...`) and IDE test runners.
- Confirmed `DemoApplicationTests` connected cleanly to my local PostgreSQL database (`candiInfo`) and initialized Hibernate/JPA without schema errors.
- Checked Surefire reports and console output to confirm passing test counts and inspect service logs.

## 4. Changes Made to AI-Generated Output
- **Replaced AssertJ with JUnit 5 Assertions:** AI initially generated `assertThat` / `assertThatThrownBy` from AssertJ, which caused compilation errors in my project. I switched to standard JUnit 5 assertions (`assertEquals`, `assertThrows`, `assertTrue`) to keep dependencies minimal.
- **Removed Unused `status` Index:** After AI flagged that `@Index(name="idx_candidate_status", columnList="status")` in `Candidate.java` referenced a non-existent column, I removed that index to match my actual schema.
- **Aligned Tests with Final Controller & Service:** Kept tests aligned with my refactored exact-match `search` endpoint (`fullName`, `email`, `location`, `minExp`, `maxExp`) and `204 No Content` delete response.

## 5. Where I Chose Not to Follow AI Recommendations (and Why)
- **Adding `assertj-core` to `pom.xml`:** Rather than adding an extra test dependency just to use `assertThat`, I chose standard JUnit 5 assertions because they are built in and sufficient for this project.
- **Testing Against H2 Only:** Although H2 was present in `pom.xml`, I chose to configure and run integration tests against **PostgreSQL** (with `@Transactional` rollbacks) so tests validate real production database behavior rather than an in-memory dialect.
- **Silencing the Mockito Agent Warning:** I kept `pom.xml` unchanged instead of adding extra `maven-surefire-plugin` JVM flags since the JDK warning does not affect test execution or results.