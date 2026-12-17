package com.matias.orderservice.exception;

import org.springframework.http.HttpStatusCode;

public class UserServiceException extends RuntimeException {

    private final HttpStatusCode status;

    public UserServiceException(String message, HttpStatusCode status) {
        super(message);
        this.status = status;
    }

    public HttpStatusCode getStatus() {
        return status;
    }
}