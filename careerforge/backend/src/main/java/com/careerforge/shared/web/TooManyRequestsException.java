package com.careerforge.shared.web;

import org.springframework.http.HttpStatus;

public class TooManyRequestsException extends ApiException {
    private final long retryAfterSeconds;

    public TooManyRequestsException(String type, String title, String detail, long retryAfterSeconds) {
        super(HttpStatus.TOO_MANY_REQUESTS, type, title, detail);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public long retryAfterSeconds() { return retryAfterSeconds; }
}
