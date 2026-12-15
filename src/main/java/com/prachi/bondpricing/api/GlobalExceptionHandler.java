package com.prachi.bondpricing.api;

import com.prachi.bondpricing.validation.InvalidBondException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(
            MethodArgumentNotValidException exception
    ) {
        Map<String, String> details = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                details.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                )
        );

        ApiError response = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Failed",
                "One or more request fields are invalid",
                details
        );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(InvalidBondException.class)
    public ResponseEntity<ApiError> handleInvalidBond(
            InvalidBondException exception
    ) {
        return createError(
                HttpStatus.BAD_REQUEST,
                "Invalid Bond",
                exception.getMessage()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(
            IllegalArgumentException exception
    ) {
        return createError(
                HttpStatus.BAD_REQUEST,
                "Invalid Request",
                exception.getMessage()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableRequest(
            HttpMessageNotReadableException exception
    ) {
        return createError(
                HttpStatus.BAD_REQUEST,
                "Malformed Request",
                "Request body contains an invalid value or format"
        );
    }

    private ResponseEntity<ApiError> createError(
            HttpStatus status,
            String error,
            String message
    ) {
        ApiError response = new ApiError(
                status.value(),
                error,
                message,
                Map.of()
        );

        return ResponseEntity.status(status).body(response);
    }
}
