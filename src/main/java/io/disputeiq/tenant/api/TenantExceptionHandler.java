package io.disputeiq.tenant.api;

import io.disputeiq.tenant.application.TenantNotFoundException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Maps tenant lookup errors to RFC 9457 {@code application/problem+json}. */
@RestControllerAdvice
public class TenantExceptionHandler {

    @ExceptionHandler(InvalidTenantHeaderException.class)
    public ProblemDetail handleInvalidTenantHeader(InvalidTenantHeaderException ex) {
        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setType(URI.create("https://disputeiq.io/errors/invalid-tenant-header"));
        problem.setTitle("Invalid Tenant Header");
        return problem;
    }

    @ExceptionHandler(TenantNotFoundException.class)
    public ProblemDetail handleNotFound(TenantNotFoundException ex) {
        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setType(URI.create("https://disputeiq.io/errors/tenant-not-found"));
        problem.setTitle("Tenant Not Found");
        return problem;
    }
}
