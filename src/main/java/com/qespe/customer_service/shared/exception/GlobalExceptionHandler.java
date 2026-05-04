package com.qespe.customer_service.shared.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Centralised HTTP error mapping.
 *
 * <p><b>Logging contract:</b> every handler logs the underlying exception at
 * an appropriate level. Earlier {@link #handleGeneric} just returned 500 with
 * no log — debugging endpoint failures meant attaching a remote debugger
 * because nothing surfaced in the container logs. Now {@code ERROR} with full
 * stack trace, so a {@code docker logs pos-customer-service | grep ERROR}
 * actually finds the cause.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NotFoundException ex) {
        // Expected during normal browsing — DEBUG, not ERROR, to avoid noise.
        log.debug("Not found: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(BadRequestException ex) {
        // 400-class is operator error; WARN gives ops visibility without
        // crying wolf.
        log.warn("Bad request: {}", ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(BusinessException ex) {
        log.warn("Business rule violation: {}", ex.getMessage());
        return build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(ConflictException ex) {
        log.warn("Conflict: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * JWT expired / malformed / signature invalid — these bubble up through the
     * permission aspect when {@link io.jsonwebtoken} parses the token.
     * Map to 401 so the frontend's axios interceptor can redirect to /login.
     * Without this, the user sees an opaque 500 and stays stuck on a page
     * that can't recover until they manually clear cookies.
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Map<String, Object>> handleExpiredJwt(ExpiredJwtException ex) {
        log.info("JWT expired: {}", ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, "JWT expirado. Vuelve a iniciar sesión.");
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<Map<String, Object>> handleJwt(JwtException ex) {
        log.warn("JWT invalid: {}", ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, "JWT inválido. Vuelve a iniciar sesión.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        // 401 if the cause looks like "no token / bad token", else 403.
        String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        HttpStatus status = (msg.contains("ausente") || msg.contains("inválido") || msg.contains("expir"))
                ? HttpStatus.UNAUTHORIZED
                : HttpStatus.FORBIDDEN;
        return build(status, ex.getMessage() != null ? ex.getMessage() : "Acceso denegado");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        log.warn("Validation failed on body: {}", ex.getMessage());
        Map<String, Object> body = baseBody(HttpStatus.BAD_REQUEST, "Validation error");
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        body.put("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintValidation(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "Constraint violation: " + ex.getMostSpecificCause().getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        // Real surprise — log full stack trace so the cause is grep-able.
        // Echo the exception class+message in the response body too: the
        // previous body just echoed ex.getMessage() (often null), giving the
        // operator nothing actionable.
        log.error("Unhandled exception in controller: {}", ex.getMessage(), ex);
        String body = "Error interno del servidor: " + ex.getClass().getSimpleName()
                + (ex.getMessage() != null ? " — " + ex.getMessage() : "");
        return build(HttpStatus.INTERNAL_SERVER_ERROR, body);
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(baseBody(status, message));
    }

    private Map<String, Object> baseBody(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return body;
    }
}
