package com.careerforge.documents;

public enum DocumentKind {
    PDF("application/pdf"),
    DOCX("application/vnd.openxmlformats-officedocument.wordprocessingml.document");

    public final String mimeType;

    DocumentKind(String mimeType) {
        this.mimeType = mimeType;
    }
}
