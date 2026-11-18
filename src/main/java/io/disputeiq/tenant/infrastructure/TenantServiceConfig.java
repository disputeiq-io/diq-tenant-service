package io.disputeiq.tenant.infrastructure;

import io.disputeiq.tenant.application.TenantDirectoryUseCase;
import io.disputeiq.tenant.domain.TenantRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Infrastructure wiring for tenant directory use cases. */
@Configuration
public class TenantServiceConfig {

    @Bean
    public TenantDirectoryUseCase tenantDirectoryUseCase(TenantRepository repository) {
        return new TenantDirectoryUseCase(repository);
    }
}
