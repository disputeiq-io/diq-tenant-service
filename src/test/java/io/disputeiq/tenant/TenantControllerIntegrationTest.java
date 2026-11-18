package io.disputeiq.tenant;

import static org.assertj.core.api.Assertions.assertThat;

import io.disputeiq.tenant.api.TenantListResponse;
import io.disputeiq.tenant.api.TenantResponse;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TenantControllerIntegrationTest {

    @Autowired private TestRestTemplate restTemplate;

    @Test
    void listsSeededTenantsAndFetchesQuotaById() {
        ResponseEntity<TenantListResponse> list =
                restTemplate.getForEntity("/api/v1/tenants", TenantListResponse.class);
        assertThat(list.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(list.getBody()).isNotNull();
        assertThat(list.getBody().items())
                .extracting(TenantResponse::slug)
                .containsExactly("acquirer-beta", "issuer-alpha");

        UUID alphaId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        ResponseEntity<TenantResponse> alpha =
                restTemplate.getForEntity("/api/v1/tenants/" + alphaId, TenantResponse.class);
        assertThat(alpha.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(alpha.getBody()).isNotNull();
        assertThat(alpha.getBody().requestsPerMinute()).isEqualTo(600);
        assertThat(alpha.getBody().monthlyTokenBudget()).isEqualTo(5_000_000L);
    }

    @Test
    void returnsNotFoundProblemDetailForUnknownTenant() {
        ResponseEntity<ProblemDetail> response =
                restTemplate.getForEntity(
                        "/api/v1/tenants/" + UUID.randomUUID(), ProblemDetail.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Tenant Not Found");
    }
}
