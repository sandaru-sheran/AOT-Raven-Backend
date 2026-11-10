package com.aotr.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AuthenticationFailureException.class)
    public ResponseEntity<ApiError> authentication(AuthenticationFailureException exception,
                                                   HttpServletRequest request) {
        return error(HttpStatus.UNAUTHORIZED, "AUTHENTICATION_FAILED", "Login incorrect", request);
    }

    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    public ResponseEntity<ApiError> missingAuthentication(
            AuthenticationCredentialsNotFoundException exception, HttpServletRequest request) {
        return error(HttpStatus.UNAUTHORIZED, "AUTHENTICATION_REQUIRED",
                "Authentication is required", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> denied(AccessDeniedException exception,
                                           HttpServletRequest request) {
        return error(HttpStatus.FORBIDDEN, "ACCESS_DENIED",
                "You are not allowed to access this resource", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException exception,
                                              HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                "The request contains invalid values", request);
    }

    @ExceptionHandler(ProviderIntegrationException.class)
    public ResponseEntity<ApiError> provider(ProviderIntegrationException exception,
                                             HttpServletRequest request) {
        return error(HttpStatus.BAD_GATEWAY, "PROVIDER_UNAVAILABLE",
                "The external provider is unavailable", request);
    }

    @ExceptionHandler(PersistenceOperationException.class)
    public ResponseEntity<ApiError> persistence(PersistenceOperationException exception,
                                                HttpServletRequest request) {
        log.error("Persistence failure id={} method={} path={}",
                CorrelationIdFilter.currentId(request), request.getMethod(), request.getRequestURI(), exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "PERSISTENCE_FAILED",
                "The requested operation could not be completed", request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException exception,
                                              HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                "The requested resource was not found", request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> noResource(NoResourceFoundException exception,
                                                HttpServletRequest request) {
        log.warn("No route or static resource id={} method={} path={}",
                CorrelationIdFilter.currentId(request), request.getMethod(), request.getRequestURI());
        return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                "The requested resource was not found", request);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> businessRule(BusinessRuleException exception,
                                                 HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "BUSINESS_RULE_VIOLATION",
                "The requested change is not allowed", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception exception, HttpServletRequest request) {
        log.error("Unexpected request failure id={} method={} path={}",
                CorrelationIdFilter.currentId(request), request.getMethod(), request.getRequestURI(), exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "The request could not be completed", request);
    }

    private ResponseEntity<ApiError> error(HttpStatus status, String code, String message,
                                           HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ApiError(
                Instant.now(), status.value(), code, message,
                CorrelationIdFilter.currentId(request)));
    }
}
