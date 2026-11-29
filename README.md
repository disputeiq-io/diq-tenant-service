# diq-tenant-service

Multi-tenant control-plane microservice managing tenant metadata, commercial plans, user-tenant role mappings, quotas, and LLM budgets for **DisputeIQ**.

- **Default Port**: `8081`
- **Endpoints**:
  - `GET /api/v1/tenants`: List configured tenants.
  - `GET /api/v1/tenants/{tenantId}`: Retrieve tenant metadata, plan, and quota limits.
  - `GET /api/v1/system/info`: Service & Java 21 virtual-thread telemetry.

## Build & Verify

```powershell
Set-Location D:\Projects\disputeiq\diq-tenant-service
.\gradlew.bat check --no-daemon
```
