package com.careerforge.documents;

import java.util.List;

/** Plain text of an uploaded document plus extraction warnings shown to the user (and later used by ATS lint). */
public record ExtractedText(DocumentKind kind, String text, int pageCount, List<String> warnings) {}
