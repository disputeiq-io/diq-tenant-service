# diq-tenant-service

Multi-tenant control-plane microservice managing tenant metadata, commercial plans, user-tenant role mappings, quotas, and LLM budgets for **DisputeIQ**.

- **Default Port**: `8081`
- **Endpoints**:
  - `GET /api/v1/tenants`: List configured tenants (including seeded `issuer-alpha`, `acquirer-beta`, and `qa-e2e` sandbox tenants).
  - `GET /api/v1/tenants/current`: Retrieve metadata, plan, and quota limits for the tenant specified by the `X-Tenant-Id` UUID header (`400 ProblemDetail` if missing or invalid).
  - `GET /api/v1/tenants/{tenantId}`: Retrieve tenant metadata, plan, and quota limits.
  - `GET /api/v1/system/info`: Service & Java 21 virtual-thread telemetry.

## Build & Verify

```powershell
Set-Location D:\Projects\disputeiq\diq-tenant-service
.\gradlew.bat check --no-daemon
```

## Helm Chart

The `chart/` directory packages `diq-tenant-service` on top of the shared `diq-helm-library` chart (`ServiceAccount`, restricted PSS `Deployment`, `ClusterIP` `Service` on port `8081`, optional `PodDisruptionBudget`, and Istio `AuthorizationPolicy` allowing `cluster.local/ns/diq-apps/sa/diq-gateway`).

Configure database connectivity via chart `env` overrides (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`) when deploying outside local defaults.

```powershell
Set-Location D:\Projects\disputeiq\diq-tenant-service
helm dependency update chart
helm lint chart
helm template diq-tenant-service chart
```
