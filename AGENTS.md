# diq-tenant-service

- **Role**: Tenants, plans, user-tenant mappings, quotas, and LLM budgets
- **Port**: 8081
- **Backing Store**: PostgreSQL (tenant_db)
- **Publishes**: tenant.lifecycle.v1
- **Consumes**: None
- **Verification**: `.\mvnw.cmd verify`

Follow `.agents/skills/disputeiq-engineering/SKILL.md`.