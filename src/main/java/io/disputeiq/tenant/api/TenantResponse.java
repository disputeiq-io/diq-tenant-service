package io.disputeiq.tenant.api;

import io.disputeiq.tenant.domain.TenantOrganization;
import java.time.Instant;
import java.util.UUID;

/** API representation of an onboarded tenant and its quotas. */
public record TenantResponse(
        UUID id,
        String slug,
        String displayName,
        String plan,
        int requestsPerMinute,
        long monthlyTokenBudget,
        boolean active,
        Instant createdAt) {

    public static TenantResponse fromDomain(TenantOrganization tenant) {
        return new TenantResponse(
                tenant.id().value(),
                tenant.slug(),
                tenant.displayName(),
                tenant.plan().name(),
                tenant.quota().requestsPerMinute(),
                tenant.quota().monthlyTokenBudget(),
                tenant.active(),
                tenant.createdAt());
    }
}
