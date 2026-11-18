CREATE TABLE IF NOT EXISTS tenant_organization (
    id UUID PRIMARY KEY,
    slug VARCHAR(64) NOT NULL UNIQUE,
    display_name VARCHAR(128) NOT NULL,
    plan VARCHAR(32) NOT NULL,
    requests_per_minute INT NOT NULL,
    monthly_token_budget BIGINT NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

INSERT INTO tenant_organization (
    id, slug, display_name, plan, requests_per_minute, monthly_token_budget, active, created_at
) VALUES
    ('11111111-1111-1111-1111-111111111111', 'issuer-alpha', 'Issuer Alpha', 'ISSUER_PRO', 600, 5000000, TRUE, CURRENT_TIMESTAMP),
    ('22222222-2222-2222-2222-222222222222', 'acquirer-beta', 'Acquirer Beta', 'ENTERPRISE', 1200, 10000000, TRUE, CURRENT_TIMESTAMP);
