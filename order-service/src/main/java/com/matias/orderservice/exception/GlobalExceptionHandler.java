package com.matias.orderservice.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.matias.orderservice.dto.ErrorApiResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import com.matias.orderservice.dto.ErrorApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Recurso no encontrado
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorApiResponse> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        ErrorApiResponse error = new ErrorApiResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // Errores de validación
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApiResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Error de validación");

        ErrorApiResponse error = new ErrorApiResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                message,
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(InvalidOrderOperationException.class)
    public ResponseEntity<ErrorApiResponse> handleInvalidOperation(
            InvalidOrderOperationException ex,
            HttpServletRequest request) {

        ErrorApiResponse error = new ErrorApiResponse(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // Errores no controlados    
@ExceptionHandler(Exception.class)
public ResponseEntity<ErrorApiResponse> handleGeneral(
        Exception ex,
        HttpServletRequest request) {

    System.err.println("========== ERROR EN GLOBAL EXCEPTION HANDLER ==========");
    System.err.println("TIPO: " + ex.getClass().getName());
    System.err.println("MENSAJE: " + ex.getMessage());
    ex.printStackTrace();
    System.err.println("=======================================================");

    ErrorApiResponse error = new ErrorApiResponse(
            LocalDateTime.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Error interno del servidor",
            request.getRequestURI()
    );

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
}


    @ExceptionHandler(UserServiceException.class)
        public ResponseEntity<ErrorApiResponse> handleUserServiceException(
                UserServiceException ex,
                HttpServletRequest request) {

        HttpStatusCode status = ex.getStatus();

        ErrorApiResponse error = new ErrorApiResponse(
                LocalDateTime.now(),
                status.value(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(status)
                .body(error);
        }


        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<ErrorApiResponse> handleResponseStatusException(
                ResponseStatusException ex,
                HttpServletRequest request) {

        ErrorApiResponse error = new ErrorApiResponse(
                LocalDateTime.now(),
                ex.getStatusCode().value(),
                ex.getReason() != null ? ex.getReason() : ex.getMessage(),
                request.getRequestURI());

        return ResponseEntity
                .status(ex.getStatusCode())
                .body(error);
        }
}