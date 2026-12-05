package com.careerforge.resume;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;

/** User-adjustable presentation. Every value is constrained so templates cannot be broken or abused (no free CSS). */
public record ResumeStyle(
        @Pattern(regexp = "sans|serif|carlito") String font,
        @DecimalMin("9.0") @DecimalMax("12.0") Double fontSizePt,
        @Pattern(regexp = "#[0-9a-fA-F]{6}") String accentColor,
        @Pattern(regexp = "compact|normal|relaxed") String spacing,
        @Pattern(regexp = "a4|letter") String pageSize) {

    public static ResumeStyle defaults() {
        return new ResumeStyle("sans", 10.5, "#1F4E79", "normal", "a4");
    }

    public ResumeStyle withDefaults() {
        ResumeStyle d = defaults();
        return new ResumeStyle(font != null ? font : d.font, fontSizePt != null ? fontSizePt : d.fontSizePt,
                accentColor != null ? accentColor : d.accentColor, spacing != null ? spacing : d.spacing,
                pageSize != null ? pageSize : d.pageSize);
    }

    /** Font family name as registered with the PDF renderer (embedded, open-licensed fonts). */
    public String pdfFontFamily() {
        return switch (font) {
            case "serif" -> "Liberation Serif";
            case "carlito" -> "Carlito";
            default -> "Liberation Sans";
        };
    }

    /** Metric-compatible system font for DOCX, so layout matches what Word users see. */
    public String docxFontFamily() {
        return switch (font) {
            case "serif" -> "Times New Roman";
            case "carlito" -> "Calibri";
            default -> "Arial";
        };
    }

    public double lineGap() {
        return switch (spacing) {
            case "compact" -> 0.6;
            case "relaxed" -> 1.4;
            default -> 1.0;
        };
    }
}
