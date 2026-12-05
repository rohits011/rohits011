package com.careerforge.resume;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

/** Renders a résumé with a Thymeleaf template. The same HTML is used for the live preview and for the PDF. */
@Component
public class HtmlRenderer {
    private final ITemplateEngine engine;

    public HtmlRenderer(ITemplateEngine engine) {
        this.engine = engine;
    }

    public String render(ResumeDocument doc, String templateId, ResumeStyle style) {
        TemplateCatalog.get(templateId); // validates the id before it is used as a template name
        Context ctx = new Context();
        ctx.setVariable("doc", doc);
        ctx.setVariable("style", style.withDefaults());
        ctx.setVariable("contactParts", contactParts(doc.header()));
        ctx.setVariable("fmt", new Fmt());
        return engine.process("resume/" + templateId, ctx);
    }

    /** Formatting helpers exposed to templates (keeps logic out of the markup). */
    public static final class Fmt {
        public String meta(ResumeDocument.Item it) {
            return metaLine(it);
        }
    }

    static String metaLine(ResumeDocument.Item it) {
        List<String> parts = new ArrayList<>();
        if (it.organization() != null && !it.organization().isBlank()) parts.add(it.organization());
        if (it.location() != null && !it.location().isBlank()) parts.add(it.location());
        if (it.dates() != null && !it.dates().isBlank()) parts.add(it.dates());
        return parts.isEmpty() ? null : String.join("  |  ", parts);
    }

    static String contactLine(ResumeDocument.Header h) {
        return String.join("  |  ", contactParts(h));
    }

    static List<String> contactParts(ResumeDocument.Header h) {
        List<String> parts = new ArrayList<>();
        if (h.email() != null) parts.add(h.email());
        if (h.phone() != null) parts.add(h.phone());
        if (h.location() != null) parts.add(h.location());
        parts.addAll(h.links());
        return parts;
    }
}
