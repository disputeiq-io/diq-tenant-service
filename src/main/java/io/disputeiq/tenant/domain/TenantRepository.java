package io.disputeiq.tenant.domain;

import io.disputeiq.platform.tenancy.TenantId;
import java.util.List;
import java.util.Optional;

/** Persistence port for tenant metadata and quotas. */
public interface TenantRepository {

    List<TenantOrganization> findAll();

    Optional<TenantOrganization> findById(TenantId tenantId);
}
