package com.backend.smart_queue_system.exception;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.backend.smart_queue_system.model.dto.ErrorResponseDto;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFoundException(RuntimeException exception) {
        ErrorResponseDto responseDto = new ErrorResponseDto(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                exception.getMessage()
            );

        return new ResponseEntity<>(responseDto, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidStatusUpdateException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidStatusUpdateException(RuntimeException exception) {
        ErrorResponseDto responseDto = new ErrorResponseDto(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Invalid Status Change",
                exception.getMessage()
            );

        return new ResponseEntity<>(responseDto, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MaxCountExceededException.class)
    public ResponseEntity<ErrorResponseDto> handleMaxCountExceededException(RuntimeException exception) {
        ErrorResponseDto responseDto = new ErrorResponseDto(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Max Count Exceeded",
                exception.getMessage()
            );

        return new ResponseEntity<>(responseDto, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponseDto> validationExceptionHandler(MethodArgumentNotValidException exception) {
            Map<String, String> errors = new HashMap<>();

            exception.getBindingResult().getAllErrors()
                    .forEach(error -> {
                        String field = ((FieldError) error).getField();
                        String message = error.getDefaultMessage();
                        errors.put(field, message);
                    });

            ErrorResponseDto responseDto = new ErrorResponseDto(
                    Instant.now(),
                    HttpStatus.BAD_REQUEST.value(),
                    "Validation failed",
                    errors
            );

            return new ResponseEntity<>(responseDto, HttpStatus.BAD_REQUEST);
        }

}
