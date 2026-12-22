## 2. `DESIGN.md` (Technical / Design Document + Scalability Plan)

```markdown
# Technical & Design Document

## 1. Architecture Overview
The application follows a standard layered Spring Boot architecture to separate concerns and keep the code easy to test and maintain:

- **Controller Layer (`CandidateController`):** Handles HTTP routing (`/api/v1/candidates`), request validation (`@Valid`), pagination defaults (`@PageableDefault(size = 20, sort = "id")`), and HTTP status codes.
- **Service Layer (`CandidateService`):** Contains business rules, input normalization (trimming whitespace, lowercasing emails), duplicate-email checks, experience-range validation (`minExp > maxExp`), transaction boundaries (`@Transactional`), and logging (`SLF4J`).
- **Repository Layer (`CandidateRepository`):** Extends `JpaRepository` and provides custom exact-match querying (`searchExact`) with Spring Data pagination.
- **DTO Layer (`CandidateRequest`, `CandidateResponse`):** Prevents exposing the JPA entity directly to API clients and enforces input validation using Jakarta Bean Validation annotations.
- **Exception Handling:** Custom domain exceptions (`CandidateNotFoundException`, `DuplicateEmailException`) and `IllegalArgumentException` map to appropriate HTTP responses (`404`, `409`, `400`).

## 2. Data Model
Table: `candidates`
- `id` (`BIGINT`, Primary Key, auto-generated `IDENTITY`)
- `full_name` (`VARCHAR(100)`, NOT NULL)
- `email` (`VARCHAR(100)`, NOT NULL, UNIQUE, indexed via `idx_candidate_email`)
- `location` (`VARCHAR(100)`, NOT NULL, indexed via `idx_candidate_location`)
- `years_of_experience` (`INTEGER`, NOT NULL)

**Design note:** Indexes are placed on `email` (unique constraint for fast duplicate checks and lookups) and `location` (to speed up filtering).

## 3. Key Engineering Decisions
- **Email Normalization:** Emails are trimmed and converted to lowercase before persistence and duplicate checks so `Aarav@Example.com` and `aarav@example.com` are treated as the same record.
- **Strict Search Semantics:** The `search` endpoint supports optional multi-criteria filtering (`fullName`, `email`, `location`, `minExp`, `maxExp`) with exact matching. When no candidate matches the provided criteria, it explicitly throws `CandidateNotFoundException` (`404`) rather than returning an empty page.
- **Validation at the Boundary:** Jakarta annotations (`@NotBlank`, `@Email`, `@Size`, `@Min(0)`, `@Max(60)`) reject invalid payloads before they reach the service layer.
- **3-Tier Testing Strategy:**
  - `CandidateServiceTest`: Fast Mockito unit tests covering business rules and edge cases.
  - `CandidateControllerTest`: `@WebMvcTest` with `MockMvc` verifying routes, JSON payloads, validation, and status codes.
  - `CandidateIntegrationTest`: `@SpringBootTest` running against PostgreSQL with `@Transactional` automatic rollbacks so test data does not pollute the database.
  - Standard JUnit 5 assertions (`assertEquals`, `assertThrows`, `assertTrue`) are used throughout to avoid extra assertion-library dependencies.

## 4. Logging & Error Handling
- Structured `SLF4J` logging records key mutations (`Created candidate id=... email=...`, `Updated candidate id=...`, `Deleted candidate id=...`).
- Invalid ranges (`minExp > maxExp`), missing records, and duplicate emails fail cleanly with meaningful error messages and standard HTTP status codes (`400`, `404`, `409`).

## 5. Evolving for Scale (Additional Requirement)
If the application grows to millions of candidates and high concurrent traffic, I would evolve it in phases:

1. **Database & Indexing Improvements**
   - Add composite indexes matching common filter combinations (e.g., `(location, years_of_experience)`).
   - Switch from offset pagination (`page`/`size`) to **cursor-based (keyset) pagination** for deep pages to avoid slow SQL `OFFSET` scans.
   - Add database migration tooling (**Flyway** or **Liquibase**) instead of relying on `ddl-auto=update`.
   - Separate read/write traffic using **PostgreSQL read replicas** for search-heavy workloads.

2. **Search Engine**
   - Offload complex multi-criteria filtering and full-text candidate search (fuzzy matching, skills, resume text) to **Elasticsearch / OpenSearch**, synced asynchronously from PostgreSQL.

3. **Caching**
   - Introduce **Redis** to cache frequently accessed candidate profiles (`GET /{id}`) and hot search queries, with cache invalidation on updates/deletes.

4. **Application & Infrastructure Scaling**
   - Keep the Spring Boot service stateless so multiple instances can run horizontally behind a **load balancer** (e.g., Docker + Kubernetes with autoscaling).
   - Add **rate limiting**, **authentication/authorization** (Spring Security + OAuth2/JWT), and audit logging.
   - Introduce **asynchronous messaging** (Kafka/RabbitMQ) for background tasks like search indexing, email notifications, and resume parsing.

5. **Observability**
   - Add Spring Boot Actuator metrics (Prometheus + Grafana), centralized logging, and distributed tracing (OpenTelemetry) to monitor slow queries and API latency.