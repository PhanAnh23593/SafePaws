package com.zippy.animal.exception;

import com.zippy.animal.base.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import static com.zippy.animal.exception.ErrorCode.*;

@RestControllerAdvice @Slf4j
public class GlobalExceptionHandler {
    private ResponseEntity<ApiResponse<Void>> error(ErrorCode code) {
        return ResponseEntity.status(code.getStatus()).body(ApiResponse.error(code.getMessage(), code.name()));
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> application(AppException ex) { return error(ex.getErrorCode()); }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
        ConstraintViolationException.class, HandlerMethodValidationException.class,
        MethodArgumentTypeMismatchException.class, MissingServletRequestPartException.class})
    public ResponseEntity<ApiResponse<Void>> invalid(Exception ex) { return error(INVALID_INPUT); }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> tooLarge(Exception ex) { return error(UPLOAD_TOO_LARGE); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> conflict(DataIntegrityViolationException ex) { return error(DATA_CONFLICT); }

    @ExceptionHandler({DataAccessException.class, org.springframework.transaction.CannotCreateTransactionException.class})
    public ResponseEntity<ApiResponse<Void>> database(Exception ex) {
        log.error("Animal database operation failed: {}", ex.getClass().getSimpleName());
        return error(DATABASE_UNAVAILABLE);
    }

    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> unauthorized() { return error(AUTH_UNAUTHORIZED); }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> forbidden() { return error(AUTH_FORBIDDEN); }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> missing() { return error(RESOURCE_NOT_FOUND); }

    @ExceptionHandler({org.springframework.web.HttpRequestMethodNotSupportedException.class,
        org.springframework.web.HttpMediaTypeNotSupportedException.class})
    public ResponseEntity<ApiResponse<Void>> unsupported(Exception ex) {
        var response = (org.springframework.web.ErrorResponse) ex;
        return ResponseEntity.status(response.getStatusCode()).headers(response.getHeaders())
            .body(ApiResponse.error(INVALID_INPUT.getMessage(), INVALID_INPUT.name()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> fallback(Exception ex) {
        log.error("Unhandled request failure: {}", ex.getClass().getName());
        return error(INTERNAL_ERROR);
    }
}
