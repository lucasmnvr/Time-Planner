package com.timeplanner.config;

import jakarta.persistence.NoResultException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
    public ResponseEntity<String> handleNotFoundExceptions(NoResultException ex)
    {
        System.out.println("In NoResultException ; Probabil nu am gasit ziua");
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleBusinessExceptions(RuntimeException ex)
    {
        System.out.println("In RuntimeException ; Alte erori dde business");
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAllOtherExceptions(Exception ex)
    {
        ex.printStackTrace();
        return new ResponseEntity<>("An error has occured: " + ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

}