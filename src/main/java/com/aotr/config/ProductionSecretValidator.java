package com.aotr.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile({"prod", "production"})
public class ProductionSecretValidator implements InitializingBean {

    private final DatabaseProperties database;
    private final JwtProperties jwt;
    private final AzureProperties azure;
    private final PortfolioProperties portfolio;

    public ProductionSecretValidator(DatabaseProperties database, JwtProperties jwt,
                                     AzureProperties azure, PortfolioProperties portfolio) {
        this.database = database;
        this.jwt = jwt;
        this.azure = azure;
        this.portfolio = portfolio;
    }

    @Override
    public void afterPropertiesSet() {
        List<String> missing = new ArrayList<>();
        require(missing, "aotr.database.url", database.getUrl());
        require(missing, "aotr.database.username", database.getUsername());
        require(missing, "aotr.database.password", database.getPassword());
        require(missing, "aotr.security.jwt.signing-secret", jwt.getSigningSecret());

        if (azure.isEnabled()) {
            require(missing, "aotr.ai.azure.endpoint", azure.getEndpoint());
            require(missing, "aotr.ai.azure.deployment", azure.getDeployment());
            require(missing, "aotr.ai.azure.api-version", azure.getApiVersion());
            require(missing, "aotr.ai.azure.api-key", azure.getApiKey());
        }
        if (portfolio.isEnabled()) {
            require(missing, "aotr.portfolio.base-url", portfolio.getBaseUrl());
            require(missing, "aotr.portfolio.authentication-token", portfolio.getAuthenticationToken());
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing required production configuration: " + String.join(", ", missing));
        }
    }

    private static void require(List<String> missing, String name, String value) {
        if (value == null || value.isBlank()) {
            missing.add(name);
        }
    }
}
