package com.matias.user_service.exception;


import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import com.matias.user_service.dto.ErrorApiResponse;
import com.matias.user_service.dto.ErrorValidationResponse;

import jakarta.servlet.http.HttpServletRequest;

/*
 * UserNotFoundException: representa un problema de negocio ("el usuario no existe").
 * throw new UserNotFoundException(...): lanza la excepción.
 * @ControllerAdvice: escucha todas las excepciones lanzadas por los controllers.
 * @ExceptionHandler(UserNotFoundException.class): le dice a Spring cómo convertir esa excepción en una respuesta HTTP (por ejemplo, un 404 Not Found).
 */
@ControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorApiResponse> handleUserNotFound(
            UserNotFoundException ex,
            HttpServletRequest request) {


    	ErrorApiResponse error = new ErrorApiResponse(
                LocalDateTime.now(),
                404,
                ex.getMessage(),
                request.getRequestURI()
        );


        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }
    
    
    //cuando falla alguna validation
    /*@ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorValidationResponse handleValidation(
            MethodArgumentNotValidException ex){


        Map<String,String> errors = new HashMap<>();


        ex.getBindingResult()
          .getFieldErrors()
          .forEach(error ->
              errors.put(
                  error.getField(),
                  error.getDefaultMessage()
              )
          );


        return new ErrorValidationResponse(errors);

    }*/
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorValidationResponse> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage())
        );

        ErrorValidationResponse response =
                new ErrorValidationResponse(errors);

        return ResponseEntity.badRequest().body(response);
    }


}