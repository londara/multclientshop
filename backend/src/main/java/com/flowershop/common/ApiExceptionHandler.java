package com.flowershop.common;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.DisconnectedClientHelper;
import java.util.LinkedHashMap;

/** Turns every error into the same JSON form, always with a "code". */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ProblemDetail shopRule(ApiException e) {
        return problem(e.status(), e.code(), e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail databaseRule(DataIntegrityViolationException e) {
        log.warn("The database refused a change: {}", e.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "CONFLICT", "ការផ្លាស់ប្តូរនេះមិនត្រូវគ្នានឹងទិន្នន័យផ្សេង");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail unexpected(Exception e, HttpServletRequest request) {
        // The visitor closed or refreshed the page before the answer was finished. Nothing is wrong
        if (DisconnectedClientHelper.isClientDisconnectedException(e)) return null;
        // Details stay in the log, never in the answer. The log line already shows the request id
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), e);
        String id = RequestIdFilter.current();
        var problem = problem(HttpStatus.INTERNAL_SERVER_ERROR, "SERVER_ERROR",
                "មានបញ្ហាកើតឡើង សូមព្យាយាមម្តងទៀត" + (id.isEmpty() ? "" : " (លេខកូដ " + id + ")"));
        problem.setProperty("requestId", id);
        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var fields = new LinkedHashMap<String, String>();
        e.getFieldErrors().forEach(f -> fields.putIfAbsent(f.getField(), f.getDefaultMessage()));
        var problem = problem(status, "INVALID_INPUT", "ព័ត៌មានខ្លះមិនត្រឹមត្រូវ");
        problem.setProperty("fields", fields);
        return ResponseEntity.status(status).body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return ResponseEntity.status(status).body(problem(status, "FILE_TOO_LARGE", "ឯកសារធំជាង 5 MB"));
    }

    /** Other Spring errors, such as broken JSON or a wrong number in the URL. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body == null && e instanceof ErrorResponse error) body = error.getBody();
        if (body instanceof ProblemDetail problem && status.is4xxClientError()) {
            problem.setDetail(status.value() == 404 ? "រកមិនឃើញទិន្នន័យ" : "សំណើមិនត្រឹមត្រូវ");
            problem.setProperty("code", status.value() == 404 ? "NOT_FOUND" : "INVALID_REQUEST");
        }
        return super.handleExceptionInternal(e, body, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatusCode status, String code, String message) {
        var problem = ProblemDetail.forStatusAndDetail(status, message);
        problem.setProperty("code", code);
        return problem;
    }
}
