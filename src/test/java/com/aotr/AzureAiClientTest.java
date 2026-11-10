package com.aotr.client.ai;

import com.aotr.config.AzureDeploymentProperties;
import com.aotr.config.AzureProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.URI;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AzureAiClientTest {

    @Test
    void routesEachTierToConfiguredDeployment() {
        AzureProperties properties = properties(true, "https://local.test/openai/v1/");
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        AzureAiClient client = new AzureAiClient(builder, properties, new ObjectMapper(), () -> "test-key");

        Map<AiTier, String> routes = Map.of(
                AiTier.LIGHT, "light-deployment",
                AiTier.STANDARD, "standard-deployment",
                AiTier.HEAVY, "heavy-deployment");
        for (String deployment : routes.values()) {
            server.expect(requestTo("https://local.test/openai/v1/responses"))
                    .andExpect(method(HttpMethod.POST))
                    .andExpect(header("api-key", "test-key"))
                    .andExpect(content().string(org.hamcrest.Matchers.containsString(deployment)))
                    .andRespond(withSuccess("""
                            {"id":"mock","output_text":"mock output","usage":{"input_tokens":1,"output_tokens":2,"total_tokens":3}}
                            """, org.springframework.http.MediaType.APPLICATION_JSON));
        }
        for (Map.Entry<AiTier, String> route : routes.entrySet()) {
            assertThat(client.complete(new AiRequest("input", route.getKey(), 10)).output())
                    .isEqualTo("mock output");
        }
        server.verify();
    }

    @Test
    void malformedOutputFailsWithoutEscalatingOrRetrying() {
        AzureProperties properties = properties(true, "https://local.test/openai/v1/");
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        AzureAiClient client = new AzureAiClient(builder, properties, new ObjectMapper(), () -> "test-key");
        server.expect(requestTo("https://local.test/openai/v1/responses"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("heavy-deployment")))
                .andRespond(withSuccess("{}", org.springframework.http.MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.complete(new AiRequest("input", AiTier.HEAVY, 10)))
                .isInstanceOf(AiInvalidResponseException.class);
        server.verify();
    }

    @Test
    void disabledAzureCannotMakeARequest() {
        AzureProperties properties = properties(false, "https://local.test/openai/v1/");
        AzureAiClient client = new AzureAiClient(RestClient.builder(), properties,
                new ObjectMapper(), () -> "test-key");

        assertThatThrownBy(() -> client.complete(new AiRequest("input", AiTier.STANDARD, 10)))
                .isInstanceOf(AiUnavailableException.class)
                .hasMessage("AI provider is disabled");
    }

    @Test
    void testRequestFactoryRejectsAzureHostsBeforeNetworkAccess() {
        AzureProperties properties = properties(true, "https://service.azure.com/openai/v1/");
        RestClient.Builder builder = RestClient.builder()
                .requestFactory(new AzureBlockingRequestFactory());
        AzureAiClient client = new AzureAiClient(builder, properties, new ObjectMapper(), () -> "test-key");

        assertThatThrownBy(() -> client.complete(new AiRequest("input", AiTier.LIGHT, 10)))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("Blocked outbound Azure request");
    }

    private static AzureProperties properties(boolean enabled, String endpoint) {
        AzureProperties properties = new AzureProperties();
        properties.setEnabled(enabled);
        properties.setEndpoint(endpoint);
        properties.setDeployments(Map.of(
                "light", deployment("light-deployment"),
                "standard", deployment("standard-deployment"),
                "heavy", deployment("heavy-deployment")));
        return properties;
    }

    private static AzureDeploymentProperties deployment(String name) {
        AzureDeploymentProperties deployment = new AzureDeploymentProperties();
        deployment.setDeployment(name);
        return deployment;
    }

    private static final class AzureBlockingRequestFactory implements ClientHttpRequestFactory {
        private final ClientHttpRequestFactory delegate =
                new org.springframework.http.client.SimpleClientHttpRequestFactory();

        @Override
        public ClientHttpRequest createRequest(URI uri, HttpMethod method) throws IOException {
            String host = uri.getHost();
            if (host != null && (host.equals("azure.com") || host.endsWith(".azure.com"))) {
                throw new AssertionError("Blocked outbound Azure request: " + host);
            }
            return delegate.createRequest(uri, method);
        }
    }
}
