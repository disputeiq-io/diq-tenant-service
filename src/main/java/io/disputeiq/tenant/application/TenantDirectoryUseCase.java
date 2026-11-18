package io.disputeiq.tenant.application;

import io.disputeiq.platform.tenancy.TenantId;
import io.disputeiq.tenant.domain.TenantOrganization;
import io.disputeiq.tenant.domain.TenantRepository;
import java.util.List;
import java.util.Objects;

/** Application service exposing tenant directory and quota metadata. */
public class TenantDirectoryUseCase {

    private final TenantRepository repository;

    public TenantDirectoryUseCase(TenantRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    public List<TenantOrganization> listAll() {
        return repository.findAll();
    }

    public TenantOrganization getById(TenantId tenantId) {
        Objects.requireNonNull(tenantId, "tenantId must not be null");
        return repository
                .findById(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
    }
}
