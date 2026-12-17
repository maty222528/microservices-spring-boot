
package com.matias.productservice.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;

import com.matias.productservice.dto.ErrorApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorApiResponse> handleResponseStatusException(
            ResponseStatusException exception,
            WebRequest request) {

        HttpStatus status = HttpStatus.valueOf(
                exception.getStatusCode().value());

        ErrorApiResponse error = new ErrorApiResponse(
                LocalDateTime.now(),
                status.value(),
                exception.getReason(),
                ((ServletWebRequest) request).getRequest().getRequestURI()
        );

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApiResponse> handleValidationException(
            MethodArgumentNotValidException exception,
            WebRequest request) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Error de validación");

        ErrorApiResponse error = new ErrorApiResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                message,
                ((ServletWebRequest) request).getRequest().getRequestURI()
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApiResponse> handleGenericException(
            Exception exception,
            WebRequest request) {

        ErrorApiResponse error = new ErrorApiResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Error interno del servidor",
                ((ServletWebRequest) request).getRequest().getRequestURI()
        );

        return ResponseEntity.internalServerError().body(error);
    }
}
