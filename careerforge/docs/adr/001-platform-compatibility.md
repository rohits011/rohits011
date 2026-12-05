# ADR-001: Platform versions and library compatibility

- Status: accepted (Phase 1)
- Context: [08-implementation-plan.md](../08-implementation-plan.md), Phase 1 step 1 (compatibility spike)

## Context

The plan targets Spring Boot 4.1, which ships Spring Framework 7, Spring Security 7 and **Jackson 3**. Jackson 3
moves the databind and core packages from `com.fasterxml.jackson` to `tools.jackson`. The document libraries (PDFBox,
POI, OpenHTMLtoPDF), the JSON Schema validator and springdoc had to work on that stack before anything was built on
them. The spike's rule was to replace any library that did not work.

## Decision

| Concern | Choice | Notes |
|---|---|---|
| Runtime | Java 21 (Gradle toolchain), Gradle 8.14.3 wrapper | Virtual threads enabled for request handling |
| Framework | Spring Boot **4.1.3** | Boot 4's split starters: `spring-boot-starter-webmvc`, `-flyway`, `-webmvc-test` |
| JSON | Jackson **3.1** (`tools.jackson`) | Annotations stay in `com.fasterxml.jackson.annotation`. Text access is `JsonNode.asString()`, not `asText()` |
| Persistence | `JdbcClient` + Flyway, PostgreSQL 17 | No JPA: the main aggregates are JSON documents (ADR-002) |
| Modules | Spring Modulith **2.1.3** | `ApplicationModules.verify()` runs in `ModularityTest` and passes |
| API docs | springdoc-openapi **3.1.1** | Off by default (`CF_API_DOCS`, `CF_SWAGGER_UI`). It brings Jackson 2 in transitively through swagger-core; application code does not use Jackson 2 |
| JSON Schema | networknt json-schema-validator **3.0.9** | Validates Jackson 3 trees directly (draft 2020-12). Used for every AI response |
| PDF in | Apache PDFBox **3.0.8** | Text extraction, page and encryption checks |
| DOCX in/out | Apache POI **5.5.1** | Import extraction and DOCX export |
| PDF out | OpenHTMLtoPDF **1.2.4** (`io.github.openhtmltopdf`, on PDFBox 3) + Thymeleaf | The same Thymeleaf template renders the live preview and the PDF; the DOCX writer works from the same résumé model. Fonts are bundled in the jar |
| Tests | JUnit 5, Testcontainers **2.0.5** (`testcontainers-postgresql`) | `CF_TEST_DB_URL` points tests at an existing database instead of Docker |
| Build hygiene | `-Xlint:all -Werror` | Warnings fail the build |
| Dependency source | Google's Maven Central mirror first, then Maven Central | Maven Central rate-limits shared CI egress addresses |

Frontend: Angular 22.3 (standalone components, signals, zoneless), Angular Material 22.3, Firebase JS SDK 13.4,
Vitest. `npm audit` is clean after one override (`@grpc/grpc-js ^1.14.7`, pulled in by the Firebase SDK).

## Findings during the build

These broke or misbehaved on this stack and are recorded so they are not rediscovered:

1. **Nested `@ConfigurationProperties` records** are `null` when their section is absent from configuration, unless
   the component is annotated `@DefaultValue`. The packaged jar crashed on start with no `careerforge.limits` section.
   It is fixed in `CareerForgeProperties`, and `CareerForgePropertiesTest` binds an empty source.
2. **Hibernate Validator 9** deprecates `@Valid` on the container (HV000271). Use `List<@Valid X>`.
3. **PostgreSQL JDBC** resolves an untyped timestamp parameter inside `CASE … THEN :p` to `text`, so the query fails at
   run time. Cast explicitly (`cast(:now as timestamptz)`). The stale-job recovery query had this bug, and the tests
   missed it because they disable the scheduler. `ScheduledMaintenanceIntegrationTest` now runs every scheduled task.
4. **springdoc** publishes `/v3/api-docs` by default. It is now opt-in.
5. **Secrets as files**: Spring Boot's config tree (`SPRING_CONFIG_IMPORT=optional:configtree:/run/secrets/`) trims a
   trailing newline from secret files. This was verified in the container.
6. **Angular's critical-CSS inlining** (beasties) emits an inline `onload` handler that the strict CSP blocks, so it is
   disabled (`inlineCritical: false`).

## Not done in the spike

- The plan listed an **arm64 image build**. Only `linux/amd64` was built and run. The base images
  (`eclipse-temurin:21-jdk` / `-jre`) are multi-arch and nothing in the build is architecture-specific, but an Ampere
  build has not been run. [deploy.md](../deploy.md) describes the Buildx command.

## Consequences

- Any new library has to work with Jackson 3 or isolate its Jackson 2 use, as swagger-core does.
- When Boot 4.1.x patch releases arrive, upgrade the plugin version. The BOM moves everything else, except the versions
  pinned in `build.gradle.kts`: springdoc, Modulith, Testcontainers, PDFBox, POI, OpenHTMLtoPDF, the schema validator,
  Bucket4j and java-uuid-generator.
