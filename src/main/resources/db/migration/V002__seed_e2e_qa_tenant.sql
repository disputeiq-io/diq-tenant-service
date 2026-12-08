INSERT INTO tenant_organization (
    id, slug, display_name, plan, requests_per_minute, monthly_token_budget, active, created_at
)
SELECT
    CAST('33333333-3333-3333-3333-333333333333' AS UUID),
    'qa-e2e',
    'QA E2E Sandbox',
    'ENTERPRISE',
    2400,
    2000000,
    TRUE,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
      FROM tenant_organization
     WHERE id = CAST('33333333-3333-3333-3333-333333333333' AS UUID)
        OR slug = 'qa-e2e'
);
