package com.careerforge.documents;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

/** Builds synthetic test documents (no real personal data). */
public final class Fixtures {
    private Fixtures() {}

    public static final String RESUME = """
            PRIYA SHARMA
            Senior Backend Engineer
            priya.sharma@example.test | +91 98765 43210 | Bengaluru, India
            linkedin.com/in/priya-sharma-test | github.com/priyatest

            SUMMARY
            Backend engineer with 7 years of experience building payment and payroll platforms in Java.

            EXPERIENCE
            Senior Software Engineer | Finly Payments | Bengaluru, India
            Jan 2021 – Present
            • Designed an event-driven settlement service on Kafka and Spring Boot handling 2M events/day.
            • Reduced p95 API latency from 800ms to 200ms by introducing Redis caching.
            • Mentored 4 engineers and led design reviews for the payments team.
            Software Engineer — Ledgerly
            Jul 2018 - Dec 2020
            • Built REST APIs in Java 11 with PostgreSQL for invoicing, used by 300 business
            customers across India.
            • Migrated deployments to Docker and Kubernetes.

            EDUCATION
            B.Tech in Computer Science, National Institute of Technology Trichy, 2014 – 2018

            SKILLS
            Languages: Java, Python, SQL, Go
            Frameworks: Spring Boot, Hibernate
            Cloud & DevOps: AWS, Docker, Kubernetes, Terraform

            CERTIFICATIONS
            AWS Certified Solutions Architect – Associate, Amazon Web Services, 2022

            PROJECTS
            Open Ledger | github.com/priyatest/open-ledger
            • Double-entry bookkeeping library in Kotlin with 1,200 GitHub stars.
            """;

    public static byte[] pdf(String text, int pages) throws IOException {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (int p = 0; p < pages; p++) {
                PDPage page = new PDPage();
                doc.addPage(page);
                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    cs.beginText();
                    cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                    cs.setLeading(11);
                    cs.newLineAtOffset(40, 750);
                    for (String line : text.split("\n")) {
                        cs.showText(line);
                        cs.newLine();
                    }
                    cs.endText();
                }
            }
            doc.save(out);
            return out.toByteArray();
        }
    }

    public static byte[] encryptedPdf() throws IOException {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.addPage(new PDPage());
            StandardProtectionPolicy policy = new StandardProtectionPolicy("owner-pw", "user-pw", new AccessPermission());
            policy.setEncryptionKeyLength(128);
            doc.protect(policy);
            doc.save(out);
            return out.toByteArray();
        }
    }

    public static byte[] docx(String text) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (String line : text.split("\n")) doc.createParagraph().createRun().setText(line);
            doc.write(out);
            return out.toByteArray();
        }
    }

    /** A ZIP whose single entry inflates to {@code bytes} zeros: a classic decompression bomb shape. */
    public static byte[] zipBomb(long bytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            zip.putNextEntry(new ZipEntry("word/document.xml"));
            byte[] zeros = new byte[1 << 20];
            for (long w = 0; w < bytes; w += zeros.length) zip.write(zeros);
            zip.closeEntry();
        }
        return out.toByteArray();
    }

    public static byte[] plainZip() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            zip.putNextEntry(new ZipEntry("readme.txt"));
            zip.write("hello".getBytes());
            zip.closeEntry();
        }
        return out.toByteArray();
    }
}
