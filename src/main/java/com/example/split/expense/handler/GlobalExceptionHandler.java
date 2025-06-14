package com.example.split.expense.handler;

import com.example.split.expense.dtos.ResponseDTO;
import com.example.split.expense.exceptions.EmailSendingException;
import com.example.split.expense.exceptions.InvalidTokenException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseDTO<?> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseDTO<?> handleIllegalStateException(IllegalStateException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseDTO<?> handleEntityNotFoundException(EntityNotFoundException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseDTO<?> handleAccessDeniedException(AccessDeniedException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler({
            InvalidTokenException.class,
            BadCredentialsException.class,
            AuthenticationCredentialsNotFoundException.class
    })
    public ResponseDTO<?> handleUnauthorizedExceptions(RuntimeException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(EmailSendingException.class)
    public ResponseDTO<?> handleEmailSendingException(EmailSendingException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.FAILED_DEPENDENCY);
    }
}
