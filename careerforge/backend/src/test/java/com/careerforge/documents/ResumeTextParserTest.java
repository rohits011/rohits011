package com.careerforge.documents;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerforge.documents.parse.DateRanges;
import com.careerforge.documents.parse.ResumeTextParser;
import com.careerforge.profile.PartialDate;
import com.careerforge.profile.ProfileModel.Verification;
import com.careerforge.taxonomy.SkillTaxonomy;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ResumeTextParserTest {
    static final YearMonth NOW = YearMonth.of(2026, 12);
    final ResumeTextParser parser = new ResumeTextParser(new SkillTaxonomy());

    @Test
    void parsesSyntheticResume() {
        var r = parser.parse(Fixtures.RESUME, NOW);
        var c = r.content();
        assertThat(c.contact().fullName()).isEqualTo("Priya Sharma");
        assertThat(c.contact().email()).isEqualTo("priya.sharma@example.test");
        assertThat(c.contact().phone()).isEqualTo("+91 98765 43210");
        assertThat(c.headline()).isEqualTo("Senior Backend Engineer");
        assertThat(c.summary()).startsWith("Backend engineer with 7 years");
        assertThat(c.links()).extracting("kind").containsExactly("linkedin", "github");

        assertThat(c.employments()).hasSize(2);
        var e1 = c.employments().get(0);
        assertThat(e1.title()).isEqualTo("Senior Software Engineer");
        assertThat(e1.company()).isEqualTo("Finly Payments");
        assertThat(e1.location()).isEqualTo("Bengaluru, India");
        assertThat(e1.start()).isEqualTo(PartialDate.parse("2021-01"));
        assertThat(e1.current()).isTrue();
        assertThat(e1.achievements()).hasSize(3);
        assertThat(e1.verification()).isEqualTo(Verification.IMPORTED_UNCONFIRMED);
        assertThat(e1.sourceSnippet()).contains("Finly Payments").contains("Jan 2021");

        var e2 = c.employments().get(1);
        assertThat(e2.title()).isEqualTo("Software Engineer");
        assertThat(e2.company()).isEqualTo("Ledgerly");
        assertThat(e2.end()).isEqualTo(PartialDate.parse("2020-12"));
        // wrapped bullet line is joined back
        assertThat(e2.achievements().get(0).text()).endsWith("used by 300 business customers across India.");

        assertThat(c.educations()).singleElement().satisfies(ed -> {
            assertThat(ed.degree()).isEqualTo("B.Tech");
            assertThat(ed.field()).isEqualTo("Computer Science");
            assertThat(ed.institution()).isEqualTo("National Institute of Technology Trichy");
            assertThat(ed.end()).isEqualTo(PartialDate.parse("2018"));
        });
        assertThat(c.skills()).extracting("name").contains("Java", "Go", "Spring Boot", "Terraform").doesNotContain("Languages");
        assertThat(c.certifications()).singleElement().satisfies(ce -> {
            assertThat(ce.name()).isEqualTo("AWS Certified Solutions Architect – Associate");
            assertThat(ce.issuedOn()).isEqualTo(PartialDate.parse("2022"));
        });
        assertThat(c.projects()).singleElement().satisfies(p -> {
            assertThat(p.name()).isEqualTo("Open Ledger");
            assertThat(p.highlights()).hasSize(1);
            assertThat(p.repoUrl()).isEqualTo("https://github.com/priyatest/open-ledger");
        });
        assertThat(r.warnings()).isEmpty();
    }

    @Test
    void warnsWhenHeadingsAreMissing() {
        var r = parser.parse("John Smith\njohn@example.test\nI write code.", NOW);
        assertThat(r.warnings()).anyMatch(w -> w.startsWith("no_experience_heading"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Jan 2020 – Present|2020-01||true",
            "January 2019 - March 2021|2019-01|2021-03|false",
            "03/2019 - 11/2021|2019-03|2021-11|false",
            "2018 to 2020|2018|2020|false",
            "2020-01 – 2022-06|2020-01|2022-06|false",
            "Sept 2017 — Current|2017-09||true",
            "Acme Corp, Jun '19 - Aug '21|2019-06|2021-08|false",
            "2019-2021|2019|2021|false"
    })
    void parsesDateRanges(String text, String start, String end, boolean current) {
        var r = DateRanges.find(text, NOW).orElseThrow();
        assertThat(r.start()).isEqualTo(PartialDate.parse(start));
        assertThat(r.end()).isEqualTo(end == null ? null : PartialDate.parse(end));
        assertThat(r.current()).isEqualTo(current);
    }

    @Test
    void ignoresNonRanges() {
        assertThat(DateRanges.find("Handled 2000-3000 requests per second", NOW)).isEmpty();
        assertThat(DateRanges.find("Version 3.2 - 4.1 migration", NOW)).isEmpty();
        assertThat(DateRanges.find("2021 – 2019", NOW)).isEmpty();
    }
}
