package io.disputeiq.tenant.application;

import io.disputeiq.platform.tenancy.TenantId;

/** Raised when a requested tenant organization does not exist. */
public class TenantNotFoundException extends RuntimeException {

    public TenantNotFoundException(TenantId tenantId) {
        super("Tenant not found: " + tenantId);
    }
}
