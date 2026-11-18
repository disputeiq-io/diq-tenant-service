package io.disputeiq.tenant.domain;

import io.disputeiq.platform.tenancy.TenantId;
import java.time.Instant;
import java.util.Objects;

/** Pure domain aggregate representing an onboarded issuer or acquirer tenant. */
public record TenantOrganization(
        TenantId id,
        String slug,
        String displayName,
        TenantPlan plan,
        TenantQuota quota,
        boolean active,
        Instant createdAt) {

    public TenantOrganization {
        Objects.requireNonNull(id, "id must not be null");
        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("slug must not be blank");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
        Objects.requireNonNull(plan, "plan must not be null");
        Objects.requireNonNull(quota, "quota must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        slug = slug.strip();
        displayName = displayName.strip();
    }
}
