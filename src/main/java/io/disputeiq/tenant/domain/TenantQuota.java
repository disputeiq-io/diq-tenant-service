package io.disputeiq.tenant.domain;

/** Per-tenant edge rate limit and LLM monthly token quota. */
public record TenantQuota(int requestsPerMinute, long monthlyTokenBudget) {

    public TenantQuota {
        if (requestsPerMinute <= 0) {
            throw new IllegalArgumentException("requestsPerMinute must be positive");
        }
        if (monthlyTokenBudget < 0) {
            throw new IllegalArgumentException("monthlyTokenBudget must be non-negative");
        }
    }
}
