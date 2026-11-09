package com.aotr;

import com.aotr.config.AzureProperties;
import com.aotr.config.DatabaseProperties;
import com.aotr.config.JwtProperties;
import com.aotr.config.PortfolioProperties;
import com.aotr.config.ProductionSecretValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductionSecretValidatorTest {

    @Test
    void rejectsMissingRequiredProductionSecrets() {
        assertThatThrownBy(() -> new ProductionSecretValidator(
                new DatabaseProperties(),
                new JwtProperties(),
                new AzureProperties(),
                new PortfolioProperties()).afterPropertiesSet())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("aotr.database.password")
                .hasMessageContaining("aotr.security.jwt.signing-secret");
    }
}
