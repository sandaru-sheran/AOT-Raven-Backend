package com.aotr;

import com.aotr.config.AzureProperties;
import com.aotr.config.JwtProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ConfigurationPropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(PropertiesConfiguration.class)
            .withPropertyValues(
                    "aotr.security.jwt.issuer=issuer",
                    "aotr.security.jwt.audience=audience",
                    "aotr.security.jwt.signing-secret=not-logged",
                    "aotr.security.jwt.access-token-ttl=10m",
                    "aotr.ai.azure.enabled=true",
                    "aotr.ai.azure.endpoint=https://approved-at-runtime",
                    "aotr.ai.azure.active-deployment=fast",
                    "aotr.ai.azure.deployments.fast.endpoint=https://fast-endpoint",
                    "aotr.ai.azure.deployments.fast.deployment=gpt-5-nano",
                    "aotr.ai.azure.maximum-output-tokens=512");

    @Test
    void bindsTypedConfigurationWithoutExposingSecrets() {
        contextRunner.run(context -> {
            JwtProperties jwt = context.getBean(JwtProperties.class);
            AzureProperties azure = context.getBean(AzureProperties.class);

            assertThat(jwt.getIssuer()).isEqualTo("issuer");
            assertThat(jwt.getAccessTokenTtl()).hasMinutes(10);
            assertThat(azure.isEnabled()).isTrue();
            assertThat(azure.getMaximumOutputTokens()).isEqualTo(512);
            assertThat(azure.getActiveDeploymentProperties()).isNotNull();
            assertThat(azure.getActiveDeploymentProperties().getDeployment())
                    .isEqualTo("gpt-5-nano");
            assertThat(context.getEnvironment().getProperty("aotr.security.jwt.signing-secret"))
                    .isEqualTo("not-logged");
        });
    }

    @EnableConfigurationProperties({JwtProperties.class, AzureProperties.class})
    static class PropertiesConfiguration {
    }
}
