package com.logimgr.auth.error;

import com.logimgr.auth.error.exception.NotFoundException;
import com.logimgr.auth.error.exception.UnauthorizedException;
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

    @org.springframework.web.bind.annotation.ExceptionHandler(NotFoundException.class)
    public ResponseEntity<StandardError> notFoundException(NotFoundException exception) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        StandardError error = new StandardError(exception.getMessage());

        return ResponseEntity.status(status).body(error);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<StandardError> unauthorizedException(UnauthorizedException exception) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        StandardError error = new StandardError(exception.getMessage());

        return ResponseEntity.status(status).body(error);
    }
}
