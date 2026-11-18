package io.disputeiq.tenant.api;

import java.util.List;

/** Collection wrapper for tenant directory responses. */
public record TenantListResponse(List<TenantResponse> items) {}
