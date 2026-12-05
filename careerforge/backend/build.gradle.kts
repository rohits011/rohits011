plugins {
    java
    id("org.springframework.boot") version "4.1.3"
}

group = "com.careerforge"
version = "0.1.0"

java {
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

val springdocVersion = "3.1.1"
val modulithVersion = "2.1.3"

dependencies {
    implementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    implementation(platform("org.springframework.modulith:spring-modulith-bom:$modulithVersion"))
    testImplementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    testImplementation(platform("org.springframework.modulith:spring-modulith-bom:$modulithVersion"))
    testImplementation(platform("org.testcontainers:testcontainers-bom:2.0.5"))

    // Web, security, validation, ops
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springdocVersion")
    implementation("org.springframework.modulith:spring-modulith-starter-core")

    // Persistence (plain JDBC + Flyway: no Hibernate, smaller heap)
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.postgresql:postgresql")

    // Caching, rate limiting, ids
    implementation("com.github.ben-manes.caffeine:caffeine")
    implementation("com.bucket4j:bucket4j_jdk17-core:8.23.0")
    implementation("com.fasterxml.uuid:java-uuid-generator:5.2.0")

    // Documents
    implementation("org.apache.pdfbox:pdfbox:3.0.8")
    implementation("org.apache.poi:poi-ooxml:5.5.1")
    implementation("io.github.openhtmltopdf:openhtmltopdf-pdfbox:1.2.4")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")

    // AI output validation (Jackson 3 based)
    implementation("com.networknt:json-schema-validator:3.0.9")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("org.springframework.modulith:spring-modulith-starter-test")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("-parameters", "-Xlint:all,-processing,-serial", "-Werror"))
}

tasks.test {
    useJUnitPlatform()
    maxHeapSize = "1g"
    // Integration tests use CF_TEST_DB_URL when set (local Postgres), else Testcontainers.
    environment("CF_TEST_DB_URL", System.getenv("CF_TEST_DB_URL") ?: "")
    testLogging { events("failed"); exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
}

tasks.bootJar { archiveFileName = "careerforge-api.jar" }
tasks.jar { enabled = false }
