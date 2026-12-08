package io.disputeiq.tenant.api;

import io.disputeiq.platform.tenancy.TenantId;
import io.disputeiq.platform.web.CorrelationHeaders;
import io.disputeiq.tenant.application.TenantDirectoryUseCase;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exposes tenant directory and quota policies for platform services and the UI. */
@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantDirectoryUseCase useCase;

    public TenantController(TenantDirectoryUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    public TenantListResponse listTenants() {
        List<TenantResponse> items =
                useCase.listAll().stream().map(TenantResponse::fromDomain).toList();
        return new TenantListResponse(items);
    }

    @GetMapping("/current")
    public TenantResponse getCurrentTenant(
            @RequestHeader(value = CorrelationHeaders.TENANT_ID, required = false)
                    String rawTenantId) {
        if (rawTenantId == null || rawTenantId.isBlank()) {
            throw new InvalidTenantHeaderException(
                    "Missing required header: " + CorrelationHeaders.TENANT_ID);
        }
        TenantId tenantId;
        try {
            tenantId = TenantId.of(rawTenantId);
        } catch (IllegalArgumentException ex) {
            throw new InvalidTenantHeaderException(
                    "Invalid UUID in header: " + CorrelationHeaders.TENANT_ID, ex);
        }
        return TenantResponse.fromDomain(useCase.getById(tenantId));
    }

    @GetMapping("/{tenantId}")
    public TenantResponse getTenant(@PathVariable UUID tenantId) {
        return TenantResponse.fromDomain(useCase.getById(new TenantId(tenantId)));
    }
}
