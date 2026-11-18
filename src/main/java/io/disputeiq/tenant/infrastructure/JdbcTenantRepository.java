package io.disputeiq.tenant.infrastructure;

import io.disputeiq.platform.tenancy.TenantId;
import io.disputeiq.tenant.domain.TenantOrganization;
import io.disputeiq.tenant.domain.TenantPlan;
import io.disputeiq.tenant.domain.TenantQuota;
import io.disputeiq.tenant.domain.TenantRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** JDBC repository backed by Flyway-managed {@code tenant_organization}. */
@Repository
public class JdbcTenantRepository implements TenantRepository {

    private final JdbcClient jdbcClient;

    public JdbcTenantRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<TenantOrganization> findAll() {
        return jdbcClient
                .sql(
                        """
                        SELECT id, slug, display_name, plan, requests_per_minute,
                               monthly_token_budget, active, created_at
                          FROM tenant_organization
                         ORDER BY slug ASC
                        """)
                .query(JdbcTenantRepository::mapRow)
                .list();
    }

    @Override
    public Optional<TenantOrganization> findById(TenantId tenantId) {
        return jdbcClient
                .sql(
                        """
                        SELECT id, slug, display_name, plan, requests_per_minute,
                               monthly_token_budget, active, created_at
                          FROM tenant_organization
                         WHERE id = :id
                        """)
                .param("id", tenantId.value())
                .query(JdbcTenantRepository::mapRow)
                .optional();
    }

    private static TenantOrganization mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new TenantOrganization(
                new TenantId(rs.getObject("id", UUID.class)),
                rs.getString("slug"),
                rs.getString("display_name"),
                TenantPlan.valueOf(rs.getString("plan")),
                new TenantQuota(
                        rs.getInt("requests_per_minute"), rs.getLong("monthly_token_budget")),
                rs.getBoolean("active"),
                rs.getObject("created_at", OffsetDateTime.class).toInstant());
    }
}
