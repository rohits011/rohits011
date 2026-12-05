package com.careerforge.taxonomy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Regression suite for deterministic skill matching: false positives and false negatives. */
class SkillTaxonomyTest {
    static final SkillTaxonomy T = new SkillTaxonomy();

    List<String> ids(String text) {
        return T.skillIds(text, false);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" contains {1}")
    @CsvSource(delimiter = '|', value = {
            "Built REST APIs in Java 17 with Spring Boot|java",
            "Built REST APIs in Java 17 with Spring Boot|spring-boot",
            "Built REST APIs in Java 17 with Spring Boot|rest-api",
            "Deployed services on K8s using Helm charts|kubernetes",
            "Deployed services on K8s using Helm charts|helm",
            "Wrote services in Go and Python|go",
            "Golang microservices|go",
            "Experience with C, C++ and C# on Linux|c",
            "Experience with C, C++ and C# on Linux|cpp",
            "Experience with C, C++ and C# on Linux|csharp",
            "Built UI with React and TypeScript|react",
            "Migrated from AngularJS to Angular 16|angularjs",
            "Migrated from AngularJS to Angular 16|angular",
            "Streaming with Apache Kafka and Kafka Streams|kafka",
            "Postgres and Redis caching layer|postgresql",
            "Postgres and Redis caching layer|redis",
            "Built mobile apps with React Native|react-native",
            "Shipped Node.js services and Vue.js frontends|nodejs",
            "Shipped Node.js services and Vue.js frontends|vue",
            "Ported ASP.NET MVC app to .NET 8|aspnet",
            "Ported ASP.NET MVC app to .NET 8|dotnet",
            "CI/CD pipelines in GitHub Actions|ci-cd",
            "CI/CD pipelines in GitHub Actions|github-actions",
            "Statistical models in R and Python|r",
            "Wrote data pipelines using PySpark on Databricks|spark",
            "Mentored 4 junior engineers|mentoring",
            "Experience with AWS (EC2, S3, Lambda functions)|s3",
            "Used Spring Boot, Spring Security and Hibernate|spring-security"
    })
    void findsSkill(String text, String skill) {
        assertThat(ids(text)).contains(skill);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" must not contain {1}")
    @CsvSource(delimiter = '|', value = {
            "Built SPA in JavaScript|java",
            "Ready to go live next quarter|go",
            "Led the go-to-market launch|go",
            "Go to market strategy for payments|go",
            "Experience with C++ and C#|c",
            "Owned R&D budget for the platform|r",
            "Raised a Series C round|c",
            "Responded to production incidents and helped teams react quickly|react",
            "Worked in spring 2021 on billing|spring",
            "Built React Native apps|react",
            "Built a tree where each node has children|nodejs",
            "Helped customers express their needs|express",
            "Swift delivery of features|swift",
            "Javanese language support|java",
            "Excellent communication|excel",
            "Maintained the C-suite reporting dashboard|c",
            "Reduced cloud costs on Oracle Cloud|oracle-db",
            "Wrote email templates for alerts@example.com|nodejs",
            "Improved Vue.js performance|vite"
    })
    void avoidsFalsePositive(String text, String skill) {
        assertThat(ids(text)).doesNotContain(skill);
    }

    @Test
    void contextRuleAcceptsAmbiguousSkillsInSkillsList() {
        assertThat(T.skillIds("Go, R, Swift", true)).containsExactly("go", "r", "swift");
        assertThat(T.skillIds("Go", false)).isEmpty();
    }

    @Test
    void longestMatchWinsAndSpansAreReported() {
        var mentions = T.find("Expert in Spring Boot", false);
        assertThat(mentions).singleElement().satisfies(m -> {
            assertThat(m.skillId()).isEqualTo("spring-boot");
            assertThat(m.matchedText()).isEqualTo("Spring Boot");
            assertThat(m.start()).isEqualTo(10);
        });
    }

    @Test
    void normalizesUserEnteredNames() {
        assertThat(T.normalize(" k8s ")).get().extracting(Skill::id).isEqualTo("kubernetes");
        assertThat(T.normalize("Postgres")).get().extracting(Skill::id).isEqualTo("postgresql");
        assertThat(T.normalize("Underwater basket weaving")).isEmpty();
    }

    @Test
    void sentenceFinalPeriodDoesNotBlockMatch() {
        assertThat(ids("Our backend is written in Java.")).contains("java");
    }
}
