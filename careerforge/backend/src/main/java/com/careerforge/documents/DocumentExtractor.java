package com.careerforge.documents;

import com.careerforge.shared.config.CareerForgeProperties;
import com.careerforge.shared.web.ApiException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Validates and extracts text from untrusted PDF/DOCX uploads with hard resource limits: size, page count,
 * zip entry count and real (not declared) uncompressed size, encryption and image-only detection.
 */
@Component
public class DocumentExtractor {
    static final int MAX_ZIP_ENTRIES = 1000;
    static final long MAX_UNZIPPED_BYTES = 40L * 1024 * 1024;
    static final int MIN_CHARS_PER_PAGE = 80;

    private final CareerForgeProperties.Limits limits;

    public DocumentExtractor(CareerForgeProperties props) {
        this.limits = props.limits();
    }

    public DocumentKind detect(byte[] bytes, String filename) {
        if (bytes.length == 0) throw ApiException.badRequest("empty-file", "The uploaded file is empty.");
        if (bytes.length > limits.maxUploadBytes()) {
            throw new ApiException(HttpStatus.CONTENT_TOO_LARGE, "file-too-large", "File too large",
                    "Files must be at most " + limits.maxUploadBytes() / (1024 * 1024) + " MB.");
        }
        if (startsWith(bytes, "%PDF-")) return DocumentKind.PDF;
        if (startsWith(bytes, "PK\u0003\u0004")) return DocumentKind.DOCX; // verified as DOCX during extraction
        if (bytes.length > 8 && (bytes[0] & 0xFF) == 0xD0 && (bytes[1] & 0xFF) == 0xCF) {
            throw unsupported("Legacy .doc files are not supported. Please save the document as .docx or PDF.");
        }
        throw unsupported("Only PDF and DOCX files are supported" + (filename == null ? "." : " (got " + safeName(filename) + ")."));
    }

    public ExtractedText extract(byte[] bytes, String filename, int maxPages) {
        DocumentKind kind = detect(bytes, filename);
        return switch (kind) {
            case PDF -> pdf(bytes, maxPages);
            case DOCX -> docx(bytes);
        };
    }

    ExtractedText pdf(byte[] bytes, int maxPages) {
        List<String> warnings = new ArrayList<>();
        try (PDDocument doc = Loader.loadPDF(bytes, "", null, null, IOUtils.createTempFileOnlyStreamCache())) {
            int pages = doc.getNumberOfPages();
            if (pages > maxPages) {
                throw ApiException.unprocessable("too-many-pages", "Document too long",
                        "The document has " + pages + " pages; the limit is " + maxPages + ".");
            }
            if (doc.isEncrypted() && !doc.getCurrentAccessPermission().canExtractContent()) {
                throw ApiException.unprocessable("encrypted-document", "Protected document",
                        "This PDF does not allow text extraction. Please upload an unprotected copy.");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            stripper.setLineSeparator("\n");
            String text = stripper.getText(doc);
            int visible = text.replaceAll("\\s", "").length();
            if (visible < MIN_CHARS_PER_PAGE * Math.max(1, pages) / 2) {
                warnings.add("image_only_pdf: Little or no selectable text was found. Scanned resumes cannot be read by many ATS; upload a text-based PDF or DOCX.");
            }
            return new ExtractedText(DocumentKind.PDF, text, pages, warnings);
        } catch (InvalidPasswordException e) {
            throw ApiException.unprocessable("encrypted-document", "Password-protected document",
                    "This PDF is password protected. Please upload an unprotected copy.");
        } catch (IOException e) {
            throw ApiException.unprocessable("unreadable-document", "Unreadable document", "The PDF could not be read.");
        }
    }

    ExtractedText docx(byte[] bytes) {
        inspectZip(bytes);
        List<String> warnings = new ArrayList<>();
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            StringBuilder sb = new StringBuilder();
            for (XWPFHeader h : doc.getHeaderList()) {
                for (XWPFParagraph p : h.getParagraphs()) appendParagraph(sb, p);
            }
            boolean tables = false;
            for (IBodyElement el : doc.getBodyElements()) {
                if (el instanceof XWPFParagraph p) appendParagraph(sb, p);
                else if (el instanceof XWPFTable t) {
                    tables = true;
                    for (XWPFTableRow row : t.getRows()) {
                        for (XWPFTableCell cell : row.getTableCells()) {
                            for (XWPFParagraph p : cell.getParagraphs()) appendParagraph(sb, p);
                        }
                    }
                }
            }
            if (tables) warnings.add("tables_used: The document uses tables for layout. Some ATS read tables out of order.");
            String xml = doc.getDocument().xmlText();
            if (xml.contains("txbxContent")) {
                warnings.add("text_boxes: Text boxes were found. Many ATS ignore text inside text boxes.");
            }
            int pages = Math.max(1, doc.getProperties().getExtendedProperties().getPages());
            return new ExtractedText(DocumentKind.DOCX, sb.toString(), pages, warnings);
        } catch (org.apache.poi.ooxml.POIXMLException | org.apache.poi.openxml4j.exceptions.NotOfficeXmlFileException e) {
            throw unsupported("The file is not a valid DOCX document.");
        } catch (IOException | RuntimeException e) {
            if (e instanceof ApiException ae) throw ae;
            throw ApiException.unprocessable("unreadable-document", "Unreadable document", "The DOCX file could not be read.");
        }
    }

    private static void appendParagraph(StringBuilder sb, XWPFParagraph p) {
        String t = p.getText();
        if (t == null || t.isBlank()) {
            sb.append('\n');
            return;
        }
        if (p.getNumID() != null) sb.append("• ");
        sb.append(t.strip()).append('\n');
    }

    /** Counts entries and actual inflated bytes; rejects zip bombs and non-DOCX archives before POI parses them. */
    static void inspectZip(byte[] bytes) {
        int entries = 0;
        long total = 0;
        boolean hasDocument = false;
        byte[] buf = new byte[8192];
        try (ZipInputStream zin = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry e;
            while ((e = zin.getNextEntry()) != null) {
                if (++entries > MAX_ZIP_ENTRIES) throw suspicious();
                if ("word/document.xml".equals(e.getName())) hasDocument = true;
                int n;
                while ((n = zin.read(buf)) > 0) {
                    total += n;
                    if (total > MAX_UNZIPPED_BYTES) throw suspicious();
                }
            }
        } catch (IOException ex) {
            throw unsupported("The file is not a valid DOCX document.");
        }
        if (!hasDocument) throw unsupported("The file is a ZIP archive but not a Word (.docx) document.");
    }

    private static ApiException suspicious() {
        return ApiException.unprocessable("suspicious-document", "Document rejected",
                "The document's compressed content is abnormally large and was rejected for safety.");
    }

    private static ApiException unsupported(String detail) {
        return new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "unsupported-file-type", "Unsupported file", detail);
    }

    private static boolean startsWith(byte[] b, String magic) {
        if (b.length < magic.length()) return false;
        for (int i = 0; i < magic.length(); i++) if (b[i] != (byte) magic.charAt(i)) return false;
        return true;
    }

    private static String safeName(String f) {
        String n = f.replaceAll("[^A-Za-z0-9._ -]", "");
        return n.length() > 60 ? n.substring(0, 60) : n;
    }

    static InputStream stream(byte[] b) {
        return new ByteArrayInputStream(b);
    }
}
