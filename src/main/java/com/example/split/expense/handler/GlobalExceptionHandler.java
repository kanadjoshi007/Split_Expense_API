package com.example.split.expense.handler;

import com.example.split.expense.dtos.ResponseDTO;
import com.example.split.expense.exceptions.EmailSendingException;
import com.example.split.expense.exceptions.InvalidTokenException;
import jakarta.persistence.EntityNotFoundException;
import com.example.split.expense.exceptions.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseDTO<?> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseDTO<?> handleEntityNotFoundException(EntityNotFoundException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseDTO<?> handleAccessDeniedException(AccessDeniedException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler({
            InvalidTokenException.class,
            BadCredentialsException.class,
            AuthenticationCredentialsNotFoundException.class
    })
    public ResponseDTO<?> handleUnauthorizedExceptions(RuntimeException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ResponseStatus(HttpStatus.FAILED_DEPENDENCY)
    @ExceptionHandler(EmailSendingException.class)
    public ResponseDTO<?> handleEmailSendingException(EmailSendingException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.FAILED_DEPENDENCY);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(BadRequestException.class)
    public ResponseDTO<?> handleBadRequestException(BadRequestException ex) {
        return ResponseDTO.error(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseDTO<?> handleValidationExceptions(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return ResponseDTO.error("There is validation error in form inputs", "Validation Error", errors, HttpStatus.BAD_REQUEST);
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ResponseDTO<?> handleAllExceptions(Exception ex) {
        ex.printStackTrace(); // ✅ Prints full trace to console
        log.error("Unexpected error occurred", ex); // optional: uses logger

        return ResponseDTO.error("Unexpected error: " + ex.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
