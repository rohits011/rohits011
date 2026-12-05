package com.careerforge.shared.web;

import org.springframework.http.HttpStatus;

/** Base for errors rendered as RFC 9457 problem details. {@code type} is a stable slug. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String type;
    private final String title;

    public ApiException(HttpStatus status, String type, String title, String detail) {
        super(detail);
        this.status = status;
        this.type = type;
        this.title = title;
    }

    public HttpStatus status() { return status; }
    public String type() { return type; }
    public String title() { return title; }

    public static ApiException notFound(String what) {
        return new ApiException(HttpStatus.NOT_FOUND, "not-found", "Not found", what + " was not found.");
    }

    public static ApiException badRequest(String type, String detail) {
        return new ApiException(HttpStatus.BAD_REQUEST, type, "Invalid request", detail);
    }

    public static ApiException unprocessable(String type, String title, String detail) {
        return new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, type, title, detail);
    }

    public static ApiException versionConflict() {
        return new ApiException(HttpStatus.PRECONDITION_FAILED, "version-conflict", "Version conflict",
                "The resource was modified by another request. Reload and try again.");
    }

    public static ApiException conflict(String type, String title, String detail) {
        return new ApiException(HttpStatus.CONFLICT, type, title, detail);
    }

    public static ApiException reauthRequired() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "reauth-required", "Recent sign-in required",
                "This action requires you to sign in again.");
    }
}
