package com.careerforge.resume;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerforge.documents.Fixtures;
import com.careerforge.documents.parse.ResumeTextParser;
import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.profile.ProfileNormalizer;
import com.careerforge.shared.config.CareerForgeProperties;
import com.careerforge.taxonomy.SkillTaxonomy;
import java.io.ByteArrayInputStream;
import java.time.YearMonth;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

class ResumeRenderingTest {
    static SkillTaxonomy taxonomy;
    static Content profile;
    static ResumeGenerator generator;
    static HtmlRenderer html;
    static PdfRenderer pdf;
    static DocxRenderer docx = new DocxRenderer();

    @BeforeAll
    static void setUp() {
        taxonomy = new SkillTaxonomy();
        var parsed = new ResumeTextParser(taxonomy).parse(Fixtures.RESUME, YearMonth.of(2026, 12));
        profile = new ProfileNormalizer(taxonomy).normalize(parsed.content());
        generator = new ResumeGenerator(taxonomy);
        var resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        html = new HtmlRenderer(engine);
        pdf = new PdfRenderer(new CareerForgeProperties(null, null,
                new CareerForgeProperties.Limits(5242880, 10, 50000, 120, 2), null));
    }

    static ResumeDocument doc(ResumeGenerator.Length length, String template) {
        return generator.generate(profile, new ResumeGenerator.Options(null, length, template, null, 0)).document();
    }

    @Test
    void generatorLinksEveryBulletToAProfileFact() {
        ResumeDocument d = doc(ResumeGenerator.Length.FULL, "classic");
        var exp = d.sections().stream().filter(s -> s.kind().equals("experience")).findFirst().orElseThrow();
        assertThat(exp.items()).hasSize(2);
        assertThat(exp.items().get(0).organization()).isEqualTo("Finly Payments");
        assertThat(exp.items().get(0).dates()).isEqualTo("Jan 2021 – Present");
        var factIds = profile.employments().stream().flatMap(e -> e.achievements().stream()).map(a -> a.id()).toList();
        exp.items().forEach(it -> it.bullets().forEach(b -> assertThat(factIds).containsAll(b.factIds()).isNotEmpty()));
        // bullet text is the fact text verbatim
        var texts = profile.employments().stream().flatMap(e -> e.achievements().stream()).map(a -> a.text()).toList();
        exp.items().forEach(it -> it.bullets().forEach(b -> assertThat(texts).contains(b.text())));
        var skills = d.sections().stream().filter(s -> s.kind().equals("skills")).findFirst().orElseThrow();
        assertThat(skills.items()).extracting(ResumeDocument.Item::title).contains("Languages", "Cloud & DevOps");
    }

    @Test
    void sectionOrderFollowsTemplateDefaults() {
        assertThat(doc(ResumeGenerator.Length.FULL, "modern").sections()).extracting(ResumeDocument.Section::kind)
                .containsExactly("summary", "skills", "experience", "projects", "education", "certifications");
    }

    @Test
    void selectionPrefersMeasurableBulletsButKeepsOriginalOrder() {
        var a = new com.careerforge.profile.ProfileModel.Achievement(null, "Owned the build pipeline", null, null, null, null);
        var b = new com.careerforge.profile.ProfileModel.Achievement(null, "Cut costs by 30%", null, null, null, null);
        var c = new com.careerforge.profile.ProfileModel.Achievement(null, "Wrote docs", null, null, null, null);
        var d = new com.careerforge.profile.ProfileModel.Achievement(null, "Led 3 engineers",
                com.careerforge.profile.ProfileModel.AchievementKind.LEADERSHIP, null, null, null);
        assertThat(ResumeGenerator.select(List.of(a, b, c, d), 2)).containsExactly(b, d);
    }

    @ParameterizedTest
    @ValueSource(strings = {"classic", "modern", "senior"})
    void pdfRoundTripKeepsContentInReadingOrder(String template) throws Exception {
        ResumeDocument d = doc(ResumeGenerator.Length.FULL, template);
        ResumeStyle style = ResumeStyle.defaults();
        String h = html.render(d, template, style);
        assertThat(h).contains("Priya Sharma").doesNotContain("<table").doesNotContain("<img");
        PdfRenderer.Rendered r = pdf.render(h, style.pdfFontFamily(), "Priya Sharma – Résumé");
        assertThat(r.pageCount()).isEqualTo(1);
        try (PDDocument p = Loader.loadPDF(r.bytes())) {
            String text = new PDFTextStripper().getText(p).replaceAll("\\s+", " ");
            assertThat(text).contains("Priya Sharma", "Senior Software Engineer", "Finly Payments",
                    "Reduced p95 API latency from 800ms to 200ms by introducing Redis caching.",
                    "National Institute of Technology Trichy", "Java, Python, SQL, Go");
            // reading order: name → first role → its bullet → second role
            assertThat(text.indexOf("Priya Sharma")).isLessThan(text.indexOf("Finly Payments"));
            assertThat(text.indexOf("Finly Payments")).isLessThan(text.indexOf("Reduced p95"));
            assertThat(text.indexOf("Reduced p95")).isLessThan(text.indexOf("Ledgerly"));
            // fonts are embedded (no reliance on viewer fonts)
            var page = p.getPage(0);
            for (var name : page.getResources().getFontNames()) {
                assertThat(page.getResources().getFont(name).isEmbedded()).isTrue();
            }
            assertThat(p.getDocumentCatalog().getStructureTreeRoot()).isNotNull(); // tagged PDF
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"classic", "modern", "senior"})
    void docxRoundTripHasStructureAndNoTablesOrTextBoxes(String template) throws Exception {
        ResumeDocument d = doc(ResumeGenerator.Length.FULL, template);
        byte[] bytes = docx.render(d, template, ResumeStyle.defaults());
        try (XWPFDocument x = new XWPFDocument(new ByteArrayInputStream(bytes));
             XWPFWordExtractor ex = new XWPFWordExtractor(x)) {
            String text = ex.getText();
            assertThat(text).contains("Priya Sharma", "Finly Payments", "Reduced p95 API latency from 800ms to 200ms",
                    "EXPERIENCE", "Languages: Java, Python, SQL, Go");
            assertThat(text.indexOf("Finly Payments")).isLessThan(text.indexOf("Ledgerly"));
            assertThat(x.getTables()).isEmpty();
            assertThat(x.getHeaderList()).isEmpty();
            assertThat(x.getAllPictures()).isEmpty();
            String xml = x.getDocument().xmlText();
            assertThat(xml).doesNotContain("txbxContent").doesNotContain("w:tbl");
            long bulletParas = x.getParagraphs().stream().filter(p -> p.getNumID() != null).count();
            assertThat(bulletParas).isGreaterThanOrEqualTo(5);
            assertThat(x.getParagraphs().stream().filter(p -> "Heading1".equals(p.getStyle())).count()).isGreaterThanOrEqualTo(5);
        }
    }

    @Test
    void htmlEscapesUserContent() {
        var c = profile;
        var evil = new Content(new com.careerforge.profile.ProfileModel.Contact("<script>alert(1)</script>", null, null, null),
                "A & B <b>bold</b>", null, null, null, null, null, c.employments(), c.skills(), null, null, null, null);
        ResumeDocument d = generator.generate(evil, new ResumeGenerator.Options(null, ResumeGenerator.Length.FULL, "classic", null, 0)).document();
        String h = html.render(d, "classic", ResumeStyle.defaults());
        assertThat(h).doesNotContain("<script>").contains("&lt;script&gt;").contains("A &amp; B &lt;b&gt;");
        // and it still renders
        assertThat(pdf.render(h, "Liberation Sans", null).pageCount()).isEqualTo(1);
    }
}
