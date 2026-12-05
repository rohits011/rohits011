package com.careerforge.resume;

import com.careerforge.resume.ResumeDocument.Bullet;
import com.careerforge.resume.ResumeDocument.Item;
import com.careerforge.resume.ResumeDocument.Section;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFAbstractNum;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFNumbering;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.poi.xwpf.usermodel.XWPFStyles;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTAbstractNum;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTLvl;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyle;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STNumberFormat;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STStyleType;
import org.springframework.stereotype.Component;

/**
 * Native Word output (not a PDF conversion): real heading styles, real bulleted lists (numbering definitions),
 * no tables, text boxes, headers/footers or images, so ATS parsers and Word users both get clean structure.
 */
@Component
public class DocxRenderer {

    public byte[] render(ResumeDocument doc, String templateId, ResumeStyle styleIn) {
        ResumeStyle style = styleIn.withDefaults();
        TemplateCatalog.get(templateId);
        String accent = templateId.equals("classic") ? "1A1A1A" : style.accentColor().substring(1).toUpperCase();
        int base = (int) Math.round(style.fontSizePt() * 2); // half-points
        String font = style.docxFontFamily();
        double gap = style.lineGap();

        try (XWPFDocument d = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            page(d, style);
            styles(d);
            BigInteger bulletNum = bullets(d);
            d.getProperties().getCoreProperties().setTitle(
                    doc.header().fullName() == null ? "Résumé" : doc.header().fullName() + " – Résumé");
            if (doc.header().fullName() != null) d.getProperties().getCoreProperties().setCreator(doc.header().fullName());

            boolean center = templateId.equals("classic");
            if (doc.header().fullName() != null) {
                XWPFParagraph p = d.createParagraph();
                p.setStyle("Title");
                if (center) p.setAlignment(ParagraphAlignment.CENTER);
                p.setSpacingAfter(40);
                run(p, doc.header().fullName(), font, base * 2 - (templateId.equals("senior") ? 4 : 0), true, false,
                        templateId.equals("modern") ? accent : "1A1A1A");
            }
            if (doc.header().headline() != null) {
                XWPFParagraph p = d.createParagraph();
                if (center) p.setAlignment(ParagraphAlignment.CENTER);
                p.setSpacingAfter(40);
                run(p, doc.header().headline(), font, base + 2, false, false, "333333");
            }
            String contact = HtmlRenderer.contactLine(doc.header());
            if (!contact.isBlank()) {
                XWPFParagraph p = d.createParagraph();
                if (center) p.setAlignment(ParagraphAlignment.CENTER);
                p.setSpacingAfter((int) (120 * gap));
                run(p, contact, font, base - 1, false, false, "333333");
            }

            for (Section s : doc.sections()) {
                XWPFParagraph h = d.createParagraph();
                h.setStyle("Heading1");
                h.setSpacingBefore((int) (200 * gap));
                h.setSpacingAfter((int) (60 * gap));
                if (!templateId.equals("modern")) {
                    h.setBorderBottom(org.apache.poi.xwpf.usermodel.Borders.SINGLE);
                }
                run(h, s.title().toUpperCase(java.util.Locale.ROOT), font, base + 2, true, false,
                        templateId.equals("modern") ? accent : "1A1A1A");

                for (Item it : s.items()) {
                    if (s.kind().equals("skills")) {
                        XWPFParagraph p = d.createParagraph();
                        p.setSpacingAfter((int) (30 * gap));
                        if (it.title() != null) run(p, it.title() + ": ", font, base, true, false, "1A1A1A");
                        run(p, it.text(), font, base, false, false, "1A1A1A");
                        continue;
                    }
                    if (s.kind().equals("summary")) {
                        XWPFParagraph p = d.createParagraph();
                        p.setSpacingAfter((int) (60 * gap));
                        run(p, it.text(), font, base, false, false, "1A1A1A");
                        continue;
                    }
                    if (it.title() != null) {
                        XWPFParagraph p = d.createParagraph();
                        p.setStyle("Heading2");
                        p.setSpacingBefore((int) (80 * gap));
                        p.setSpacingAfter(0);
                        p.setKeepNext(true);
                        run(p, it.title(), font, base + 1, true, false, "1A1A1A");
                    }
                    String meta = HtmlRenderer.metaLine(it);
                    if (meta != null) {
                        XWPFParagraph p = d.createParagraph();
                        p.setSpacingAfter((int) (30 * gap));
                        p.setKeepNext(!it.bullets().isEmpty());
                        run(p, meta, font, base - 1, templateId.equals("senior"), templateId.equals("classic"), "444444");
                    }
                    if (it.text() != null) {
                        XWPFParagraph p = d.createParagraph();
                        p.setSpacingAfter((int) (30 * gap));
                        run(p, it.text(), font, base, false, false, "1A1A1A");
                    }
                    for (Bullet b : it.bullets()) {
                        XWPFParagraph p = d.createParagraph();
                        p.setStyle("ListParagraph");
                        p.setNumID(bulletNum);
                        p.setSpacingAfter((int) (20 * gap));
                        run(p, b.text(), font, base, false, false, "1A1A1A");
                    }
                }
            }
            d.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("DOCX rendering failed", e);
        }
    }

    private static void run(XWPFParagraph p, String text, String font, int halfPoints, boolean bold, boolean italic,
                            String color) {
        XWPFRun r = p.createRun();
        r.setText(text);
        r.setFontFamily(font);
        r.setFontSize(halfPoints / 2.0);
        r.setBold(bold);
        r.setItalic(italic);
        r.setColor(color);
    }

    private static void page(XWPFDocument d, ResumeStyle style) {
        CTSectPr sect = d.getDocument().getBody().isSetSectPr() ? d.getDocument().getBody().getSectPr()
                : d.getDocument().getBody().addNewSectPr();
        CTPageSz size = sect.isSetPgSz() ? sect.getPgSz() : sect.addNewPgSz();
        boolean letter = "letter".equals(style.pageSize());
        size.setW(BigInteger.valueOf(letter ? 12240 : 11906));
        size.setH(BigInteger.valueOf(letter ? 15840 : 16838));
        CTPageMar mar = sect.isSetPgMar() ? sect.getPgMar() : sect.addNewPgMar();
        long m = switch (style.spacing()) {
            case "compact" -> 720;
            case "relaxed" -> 1080;
            default -> 900;
        };
        mar.setTop(BigInteger.valueOf(m));
        mar.setBottom(BigInteger.valueOf(m));
        mar.setLeft(BigInteger.valueOf(m));
        mar.setRight(BigInteger.valueOf(m));
    }

    /** Defines Title, Heading1, Heading2 and ListParagraph so Word's navigation pane and ATS parsers see structure. */
    private static void styles(XWPFDocument d) {
        XWPFStyles styles = d.createStyles();
        addStyle(styles, "Title", "Title", 0);
        addStyle(styles, "Heading1", "heading 1", 1);
        addStyle(styles, "Heading2", "heading 2", 2);
        addStyle(styles, "ListParagraph", "List Paragraph", -1);
    }

    private static void addStyle(XWPFStyles styles, String id, String name, int outlineLevel) {
        CTStyle ct = CTStyle.Factory.newInstance();
        ct.setStyleId(id);
        ct.setType(STStyleType.PARAGRAPH);
        ct.addNewName().setVal(name);
        ct.addNewQFormat();
        if (outlineLevel >= 0) ct.addNewPPr().addNewOutlineLvl().setVal(BigInteger.valueOf(outlineLevel));
        styles.addStyle(new XWPFStyle(ct, styles));
    }

    private static BigInteger bullets(XWPFDocument d) {
        CTAbstractNum abs = CTAbstractNum.Factory.newInstance();
        abs.setAbstractNumId(BigInteger.ZERO);
        CTLvl lvl = abs.addNewLvl();
        lvl.setIlvl(BigInteger.ZERO);
        lvl.addNewNumFmt().setVal(STNumberFormat.BULLET);
        lvl.addNewLvlText().setVal("•");
        lvl.addNewStart().setVal(BigInteger.ONE);
        var ind = lvl.addNewPPr().addNewInd();
        ind.setLeft(BigInteger.valueOf(360));
        ind.setHanging(BigInteger.valueOf(240));
        XWPFNumbering numbering = d.createNumbering();
        BigInteger absId = numbering.addAbstractNum(new XWPFAbstractNum(abs, numbering));
        return numbering.addNum(absId);
    }
}
