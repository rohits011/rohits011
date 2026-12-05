package com.careerforge.resume;

import com.careerforge.shared.config.CareerForgeProperties;
import com.careerforge.shared.web.ApiException;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.outputdevice.helper.ExternalResourceControlPriority;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * HTML → PDF with OpenHTMLtoPDF. Fonts are embedded (open-licensed, bundled), external resources are refused,
 * output is tagged (PDF/UA) for accessibility and text extraction. Concurrency is capped to protect a small VM.
 */
@Component
public class PdfRenderer {
    public record Rendered(byte[] bytes, int pageCount) {}

    private static final Map<String, String> FONT_FILES = Map.of(
            "Liberation Sans", "LiberationSans", "Liberation Serif", "LiberationSerif", "Carlito", "Carlito");
    private final Map<String, byte[]> fontCache = new ConcurrentHashMap<>();
    private final Semaphore permits;

    public PdfRenderer(CareerForgeProperties props) {
        this.permits = new Semaphore(props.limits().maxConcurrentRenders());
    }

    public Rendered render(String html, String fontFamily, String title) {
        boolean acquired;
        try {
            acquired = permits.tryAcquire(20, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            acquired = false;
        }
        if (!acquired) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "renderer-busy", "Renderer busy",
                    "Too many documents are being rendered right now. Please retry in a few seconds.");
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(64 * 1024);
            PdfRendererBuilder b = new PdfRendererBuilder();
            b.usePdfUaAccessibility(true);
            b.withProducer("CareerForge");
            b.useExternalResourceAccessControl((uri, type) -> false, ExternalResourceControlPriority.RUN_BEFORE_RESOLVING_URI);
            b.useExternalResourceAccessControl((uri, type) -> false, ExternalResourceControlPriority.RUN_AFTER_RESOLVING_URI);
            registerFamily(b, fontFamily);
            b.withHtmlContent(html, null);
            b.toStream(out);
            b.run();
            byte[] bytes = out.toByteArray();
            try (PDDocument d = Loader.loadPDF(bytes)) {
                if (title != null) d.getDocumentInformation().setTitle(title);
                return new Rendered(bytes, d.getNumberOfPages());
            }
        } catch (IOException e) {
            throw new IllegalStateException("PDF rendering failed", e);
        } finally {
            permits.release();
        }
    }

    private void registerFamily(PdfRendererBuilder b, String family) {
        String base = FONT_FILES.getOrDefault(family, "LiberationSans");
        String fam = FONT_FILES.containsKey(family) ? family : "Liberation Sans";
        face(b, fam, base + "-Regular.ttf", 400, FontStyle.NORMAL);
        face(b, fam, base + "-Bold.ttf", 700, FontStyle.NORMAL);
        face(b, fam, base + "-Italic.ttf", 400, FontStyle.ITALIC);
        face(b, fam, base + "-BoldItalic.ttf", 700, FontStyle.ITALIC);
    }

    private void face(PdfRendererBuilder b, String family, String file, int weight, FontStyle style) {
        byte[] data = fontCache.computeIfAbsent(file, f -> {
            try (InputStream in = PdfRenderer.class.getResourceAsStream("/fonts/" + f)) {
                if (in == null) throw new IllegalStateException("Missing bundled font " + f);
                return in.readAllBytes();
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        });
        b.useFont(() -> new ByteArrayInputStream(data), family, weight, style, true);
    }
}
