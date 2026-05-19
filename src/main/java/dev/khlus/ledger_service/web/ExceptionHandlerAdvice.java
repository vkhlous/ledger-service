package dev.khlus.ledger_service.web;

import dev.khlus.ledger_service.exception.ErrorCode;
import dev.khlus.ledger_service.exception.LedgerException;
import dev.khlus.ledger_service.web.dto.LSErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class ExceptionHandlerAdvice {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<LSErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest()
                .body(new LSErrorResponse(ErrorCode.ARGUMENT_NOT_VALID, message, null));

    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<LSErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(new LSErrorResponse(ErrorCode.ARGUMENT_NOT_VALID, "Malformed request body", null));
    }


    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<LSErrorResponse> handleConstraintViolationException(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest()
                .body(new LSErrorResponse(ErrorCode.ARGUMENT_NOT_VALID, message, null));

    }

    @ExceptionHandler(LedgerException.class)
    public ResponseEntity<LSErrorResponse> handleLedgerServiceException(LedgerException ex) {
        LSErrorResponse errorResponse = new LSErrorResponse(ex.getErrorCode(), ex.getErrorCode().getDescription(), ex.getAccountId());
        return ResponseEntity.status(ex.getErrorCode().getHttpStatus()).body(errorResponse);
    }
}
