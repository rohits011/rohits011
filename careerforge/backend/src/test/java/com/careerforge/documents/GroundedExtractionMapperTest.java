package com.careerforge.documents;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerforge.documents.parse.AiResumeExtraction;
import com.careerforge.documents.parse.AiResumeExtraction.Bullet;
import com.careerforge.documents.parse.AiResumeExtraction.Cert;
import com.careerforge.documents.parse.AiResumeExtraction.Contact;
import com.careerforge.documents.parse.AiResumeExtraction.Edu;
import com.careerforge.documents.parse.AiResumeExtraction.Job;
import com.careerforge.documents.parse.AiResumeExtraction.Link;
import com.careerforge.documents.parse.AiResumeExtraction.Proj;
import com.careerforge.documents.parse.GroundedExtractionMapper;
import com.careerforge.profile.PartialDate;
import com.careerforge.profile.ProfileModel;
import com.careerforge.profile.ProfileModel.Verification;
import java.util.List;
import org.junit.jupiter.api.Test;

class GroundedExtractionMapperTest {
    final GroundedExtractionMapper mapper = new GroundedExtractionMapper(Fixtures.RESUME);

    static AiResumeExtraction extraction(List<Job> jobs, List<String> skills) {
        return new AiResumeExtraction(
                new Contact("Priya Sharma", "priya.sharma@example.test", "+91-98765-43210", "Bengaluru, India"),
                "Senior Backend Engineer", null,
                List.of(new Link("github", "https://github.com/priyatest"), new Link(null, "https://evil.example/phish")),
                jobs,
                List.of(new Edu("National Institute of Technology Trichy", "B.Tech", "Computer Science", "2014", "2018", null,
                        "B.Tech in Computer Science, National Institute of Technology Trichy, 2014 – 2018"),
                        new Edu("Stanford University", "MS", "Computer Science", "2019", "2020", null, "MS, Stanford University")),
                skills,
                List.of(new Cert("AWS Certified Solutions Architect – Associate", "Amazon Web Services", "2022", null,
                        "AWS Certified Solutions Architect – Associate, Amazon Web Services, 2022")),
                List.of(new Proj("Open Ledger", null, null, "github.com/priyatest/open-ledger",
                        List.of("Double-entry bookkeeping library in Kotlin with 1,200 GitHub stars."),
                        "Open Ledger | github.com/priyatest/open-ledger")));
    }

    static Job finly() {
        return new Job("Finly Payments", "Senior Software Engineer", "Bengaluru, India", null, "2021-01", null, true,
                "Senior Software Engineer | Finly Payments | Bengaluru, India",
                List.of(new Bullet("Reduced p95 API latency from 800ms to 200ms by introducing Redis caching.", "achievement"),
                        new Bullet("Increased revenue by 40% through a new pricing engine.", "achievement")));
    }

    @Test
    void keepsGroundedFactsAndMarksThemUnconfirmed() {
        var r = mapper.map(extraction(List.of(finly()), List.of("Java", "Kubernetes", "Terraform")));
        ProfileModel.Content c = r.content();
        assertThat(c.contact().fullName()).isEqualTo("Priya Sharma");
        assertThat(c.contact().phone()).isEqualTo("+91-98765-43210"); // digits match even though formatting differs
        assertThat(c.employments()).hasSize(1);
        var job = c.employments().get(0);
        assertThat(job.verification()).isEqualTo(Verification.IMPORTED_UNCONFIRMED);
        assertThat(job.current()).isTrue();
        assertThat(job.start()).isEqualTo(PartialDate.parse("2021-01"));
        assertThat(job.sourceSnippet()).contains("Finly Payments");
        assertThat(c.skills()).extracting(ProfileModel.ProfileSkill::name).containsExactly("Java", "Kubernetes", "Terraform");
        assertThat(c.certifications()).hasSize(1);
        assertThat(c.projects()).hasSize(1);
        assertThat(c.projects().get(0).url()).isEqualTo("https://github.com/priyatest/open-ledger");
    }

    @Test
    void dropsFabricatedItemsAndCountsThem() {
        Job invented = new Job("Google", "Staff Engineer", null, null, "2016-01", "2017-01", false,
                "Staff Engineer at Google, 2016 - 2017", List.of());
        var r = mapper.map(extraction(List.of(finly(), invented), List.of("Java", "Rust", "Scala")));
        var c = r.content();
        assertThat(c.employments()).extracting(ProfileModel.Employment::company).containsExactly("Finly Payments");
        // the invented revenue bullet is not in the source
        assertThat(c.employments().get(0).achievements()).hasSize(1);
        assertThat(c.skills()).extracting(ProfileModel.ProfileSkill::name).containsExactly("Java");
        assertThat(c.educations()).extracting(ProfileModel.Education::institution)
                .containsExactly("National Institute of Technology Trichy");
        assertThat(c.links()).extracting(ProfileModel.Link::url).containsExactly("https://github.com/priyatest");
        // google job, revenue bullet, Rust, Scala, Stanford
        assertThat(r.droppedItems()).isEqualTo(5);
        assertThat(r.warnings()).anySatisfy(w -> assertThat(w).contains("5 item(s)").contains("could not be found"));
    }

    @Test
    void clearsUnsupportedFieldValuesWithoutDroppingTheItem() {
        Job wrongDates = new Job("Ledgerly", "Software Engineer", "Mumbai", null, "2009-07", "2020-12", true,
                "Software Engineer — Ledgerly", List.of());
        var r = mapper.map(extraction(List.of(wrongDates), List.of()));
        var job = r.content().employments().get(0);
        assertThat(job.location()).isNull();           // "Mumbai" is not in the résumé
        assertThat(job.start()).isNull();              // 2009 is not in the résumé
        assertThat(job.current()).isFalse();           // evidence does not say "Present"
        assertThat(job.end()).isEqualTo(PartialDate.parse("2020-12"));
        assertThat(r.droppedFields()).isGreaterThanOrEqualTo(2);
    }
}
