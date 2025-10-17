package com.logimgr.auth.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class ExceptionHandler {

    @org.springframework.web.bind.annotation.ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<StandardError>> invalidRequestException(MethodArgumentNotValidException exception) {
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        List<StandardError> errors = exception.getAllErrors().stream()
                .map(error -> new StandardError(error.getDefaultMessage()))
                .toList();

        return ResponseEntity.status(httpStatus).body(errors);
    }
}
