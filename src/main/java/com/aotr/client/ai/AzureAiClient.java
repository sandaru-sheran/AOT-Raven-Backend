package com.aotr.client.ai;

import com.aotr.config.AzureDeploymentProperties;
import com.aotr.config.AzureProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

@Component
@ConditionalOnProperty(name = "aotr.ai.provider", havingValue = "azure", matchIfMissing = true)
public class AzureAiClient implements AiClient {
    private final RestClient client;
    private final AzureProperties properties;
    private final ObjectMapper mapper;
    private final Supplier<String> apiKeySupplier;

    @Autowired
    public AzureAiClient(RestClient.Builder builder, AzureProperties properties, ObjectMapper mapper) {
        this(builder, properties, mapper, () -> System.getenv("AOTR_AZURE_API_KEY"));
    }

    AzureAiClient(RestClient.Builder builder, AzureProperties properties, ObjectMapper mapper,
                  Supplier<String> apiKeySupplier) {
        this.client = builder.build();
        this.properties = properties;
        this.mapper = mapper;
        this.apiKeySupplier = Objects.requireNonNull(apiKeySupplier);
    }

    @Override
    public AiResponse complete(AiRequest request) {
        if (!properties.isEnabled()) throw new AiUnavailableException("AI provider is disabled");
        if (request.input().matches("(?is).*(?:api[-_ ]?key|authorization|password|secret)\\s*[:=].*")
                || request.input().matches("(?is).*bearer\\s+\\S+.*")) {
            throw new AiInvalidResponseException("AI input contains prohibited sensitive data");
        }
        String key = apiKeySupplier.get();
        if (key == null || key.isBlank()) throw new AiUnavailableException("AI provider is not configured");
        String deployment = deployment(request.tier());
        int bound = Math.min(request.maximumOutputTokens(), properties.getMaximumOutputTokens());
        if (bound < 1) throw new AiInvalidResponseException("AI output bound is invalid");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", deployment);
        body.put("input", request.input());
        body.put("max_output_tokens", bound);

        int attempts = Math.max(0, Math.min(1, properties.getMaximumRetries())) + 1;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                RawResult raw = client.post().uri(endpoint()).header("api-key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body).exchange((req, response) -> new RawResult(
                                response.getStatusCode().value(), response.getHeaders(),
                                response.getBody().readAllBytes()));
                if (raw.status == 429) {
                    if (attempt < attempts) continue;
                    throw new AiRateLimitedException("AI provider rate limit", retryAfter(raw.headers));
                }
                if (raw.status >= 500) {
                    if (attempt < attempts) continue;
                    throw new AiUnavailableException("AI provider unavailable");
                }
                if (raw.status < 200 || raw.status >= 300) {
                    throw new AiUnavailableException("AI provider request failed");
                }
                return parse(raw.body, bound);
            } catch (ResourceAccessException e) {
                if (attempt == attempts) throw new AiTimeoutException("AI provider timed out", e);
            }
        }
        throw new AiUnavailableException("AI provider unavailable");
    }

    private AiResponse parse(byte[] bytes, int bound) {
        try {
            JsonNode root = mapper.readTree(bytes);
            String output = root.path("output_text").asText(null);
            if (output == null) {
                for (JsonNode item : root.path("output")) {
                    for (JsonNode content : item.path("content")) {
                        if ("output_text".equals(content.path("type").asText())) {
                            output = content.path("text").asText(null);
                            if (output != null) break;
                        }
                    }
                    if (output != null) break;
                }
            }
            if (output == null || output.isBlank()) {
                throw new AiInvalidResponseException("AI provider returned invalid output");
            }
            JsonNode usage = root.path("usage");
            int input = usage.path("input_tokens").isInt() ? usage.path("input_tokens").asInt() : -1;
            int outputTokens = usage.path("output_tokens").isInt() ? usage.path("output_tokens").asInt() : -1;
            int total = usage.path("total_tokens").isInt() ? usage.path("total_tokens").asInt() : -1;
            if (outputTokens > bound) throw new AiInvalidResponseException("AI provider exceeded output bound");
            return new AiResponse(output, new AiUsage(input, outputTokens, total), root.path("id").asText(""));
        } catch (AiInvalidResponseException e) {
            throw e;
        } catch (Exception e) {
            throw new AiInvalidResponseException("AI provider returned malformed output", e);
        }
    }

    private String endpoint() {
        String endpoint = properties.getEndpoint();
        if (endpoint == null || endpoint.isBlank()) throw new AiUnavailableException("AI provider is not configured");
        endpoint = endpoint.endsWith("/") ? endpoint : endpoint + "/";
        if (!endpoint.endsWith("/openai/v1/")) {
            throw new AiUnavailableException("AI provider endpoint is not configured for v1");
        }
        return endpoint + "responses";
    }

    private String deployment(AiTier tier) {
        String name = tier.name().toLowerCase();
        AzureDeploymentProperties route = properties.getDeployments().get(name);
        String deployment = route == null ? null : route.getDeployment();
        if (deployment == null || deployment.isBlank()) throw new AiUnavailableException("AI deployment is not configured");
        return deployment;
    }

    private Duration retryAfter(HttpHeaders headers) {
        try {
            return headers.getFirst("Retry-After") == null ? Duration.ZERO :
                    Duration.ofSeconds(Long.parseLong(headers.getFirst("Retry-After")));
        } catch (NumberFormatException e) {
            return Duration.ZERO;
        }
    }

    @Override
    public AiCapabilities capabilities() {
        return new AiCapabilities(true, properties.getMaximumOutputTokens());
    }

    private record RawResult(int status, HttpHeaders headers, byte[] body) {}
}
