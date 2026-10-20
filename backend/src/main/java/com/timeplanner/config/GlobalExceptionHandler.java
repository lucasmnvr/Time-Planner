package com.timeplanner.config;

import jakarta.persistence.NoResultException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler
{
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDatabaseExceptions(DataIntegrityViolationException ex)
    {
        System.err.println("Database Error: " + ex.getMessage());
        return new ResponseEntity<>("A server error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler({NoResultException.class, EmptyResultDataAccessException.class})
    public ResponseEntity<String> handleNotFoundExceptions(RuntimeException ex)
    {
        System.out.println("In NoResultException ; Probabil nu am gasit ziua");
        return new ResponseEntity<>("Not found exception", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationExceptions(MethodArgumentNotValidException ex)
    {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Invalid input data");
        return new ResponseEntity<>(errorMessage, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> handleTypeMismatchExceptions(MethodArgumentTypeMismatchException ex)
    {
        return new ResponseEntity<>("Invalid parameter type for: " + ex.getName(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleBusinessExceptions(RuntimeException ex)
    {
        System.out.println("In RuntimeException ; Alte erori de business");
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAllOtherExceptions(Exception ex)
    {
        ex.printStackTrace();
        return new ResponseEntity<>("An error has occured: " + ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
}