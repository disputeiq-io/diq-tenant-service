package io.disputeiq.tenant.api;

/** Raised when the {@code X-Tenant-Id} request header is missing, blank, or not a valid UUID. */
public class InvalidTenantHeaderException extends RuntimeException {

    public InvalidTenantHeaderException(String message) {
        super(message);
    }

    public InvalidTenantHeaderException(String message, Throwable cause) {
        super(message, cause);
    }
}
