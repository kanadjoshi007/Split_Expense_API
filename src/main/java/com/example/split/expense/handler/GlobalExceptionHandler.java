package com.example.split.expense.handler;

import com.example.split.expense.dtos.ResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseDTO<?> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseDTO.error(ex.getMessage());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseDTO<?> handleEntityNotFoundException(EntityNotFoundException ex) {
        return ResponseDTO.error(ex.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseDTO<?> handleBadCredentialsException(BadCredentialsException  ex) {
        return ResponseDTO.error(ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseDTO<?> handleAccessDeniedException(AccessDeniedException  ex) {
        return ResponseDTO.error(ex.getMessage());
    }


}
