package io.disputeiq.tenant;

import static org.assertj.core.api.Assertions.assertThat;

import io.disputeiq.tenant.api.TenantListResponse;
import io.disputeiq.tenant.api.TenantResponse;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TenantControllerIntegrationTest {

    private static final UUID QA_TENANT_ID =
            UUID.fromString("33333333-3333-3333-3333-333333333333");

    @Autowired private TestRestTemplate restTemplate;

    @Test
    void listsSeededTenantsAndFetchesQuotaById() {
        ResponseEntity<TenantListResponse> list =
                restTemplate.getForEntity("/api/v1/tenants", TenantListResponse.class);
        assertThat(list.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(list.getBody()).isNotNull();
        assertThat(list.getBody().items())
                .extracting(TenantResponse::slug)
                .containsExactly("acquirer-beta", "issuer-alpha", "qa-e2e");

        UUID alphaId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        ResponseEntity<TenantResponse> alpha =
                restTemplate.getForEntity("/api/v1/tenants/" + alphaId, TenantResponse.class);
        assertThat(alpha.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(alpha.getBody()).isNotNull();
        assertThat(alpha.getBody().requestsPerMinute()).isEqualTo(600);
        assertThat(alpha.getBody().monthlyTokenBudget()).isEqualTo(5_000_000L);

        ResponseEntity<TenantResponse> qaTenant =
                restTemplate.getForEntity("/api/v1/tenants/" + QA_TENANT_ID, TenantResponse.class);
        assertThat(qaTenant.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(qaTenant.getBody()).isNotNull();
        assertThat(qaTenant.getBody().slug()).isEqualTo("qa-e2e");
        assertThat(qaTenant.getBody().displayName()).isEqualTo("QA E2E Sandbox");
        assertThat(qaTenant.getBody().requestsPerMinute()).isEqualTo(2400);
        assertThat(qaTenant.getBody().monthlyTokenBudget()).isEqualTo(2_000_000L);
        assertThat(qaTenant.getBody().active()).isTrue();
    }

    @Test
    void returnsCurrentTenantForValidHeader() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Tenant-Id", QA_TENANT_ID.toString());

        ResponseEntity<TenantResponse> response =
                restTemplate.exchange(
                        "/api/v1/tenants/current",
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        TenantResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(QA_TENANT_ID);
        assertThat(response.getBody().slug()).isEqualTo("qa-e2e");
        assertThat(response.getBody().requestsPerMinute()).isEqualTo(2400);
        assertThat(response.getBody().monthlyTokenBudget()).isEqualTo(2_000_000L);
    }

    @Test
    void returnsBadRequestProblemDetailWhenCurrentTenantHeaderMissingOrInvalid() {
        ResponseEntity<ProblemDetail> missing =
                restTemplate.getForEntity("/api/v1/tenants/current", ProblemDetail.class);
        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(missing.getBody()).isNotNull();
        assertThat(missing.getBody().getTitle()).isEqualTo("Invalid Tenant Header");

        HttpHeaders blankHeaders = new HttpHeaders();
        blankHeaders.set("X-Tenant-Id", "   ");
        ResponseEntity<ProblemDetail> blank =
                restTemplate.exchange(
                        "/api/v1/tenants/current",
                        HttpMethod.GET,
                        new HttpEntity<>(blankHeaders),
                        ProblemDetail.class);
        assertThat(blank.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(blank.getBody()).isNotNull();
        assertThat(blank.getBody().getTitle()).isEqualTo("Invalid Tenant Header");

        HttpHeaders invalidHeaders = new HttpHeaders();
        invalidHeaders.set("X-Tenant-Id", "not-a-uuid");
        ResponseEntity<ProblemDetail> invalid =
                restTemplate.exchange(
                        "/api/v1/tenants/current",
                        HttpMethod.GET,
                        new HttpEntity<>(invalidHeaders),
                        ProblemDetail.class);
        assertThat(invalid.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(invalid.getBody()).isNotNull();
        assertThat(invalid.getBody().getTitle()).isEqualTo("Invalid Tenant Header");
    }

    @Test
    void returnsNotFoundProblemDetailForUnknownCurrentTenant() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Tenant-Id", UUID.randomUUID().toString());
        ResponseEntity<ProblemDetail> response =
                restTemplate.exchange(
                        "/api/v1/tenants/current",
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        ProblemDetail.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Tenant Not Found");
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
