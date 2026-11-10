package com.aotr;

import com.aotr.entity.RefreshToken;
import com.aotr.entity.UserAccount;
import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class UuidMappingTest {

    @Test
    void hibernateUuidJdbcTypeMatchesIdentitySchema() throws Exception {
        MutablePropertySources sources = new MutablePropertySources();
        for (PropertySource<?> source : new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yml"))) {
            sources.addLast(source);
        }
        String jdbcType = sources.get("application")
                .getProperty("spring.jpa.properties.hibernate.type.preferred_uuid_jdbc_type").toString();
        String migration = Files.readString(Path.of(
                "src", "main", "resources", "db", "migration", "V2__identity_tables.sql"));

        assertThat(jdbcType).isEqualTo("CHAR");
        assertThat(migration).contains("id CHAR(36) NOT NULL", "user_account_id CHAR(36) NOT NULL");
        assertThat(UserAccount.class.getDeclaredField("id").getType()).isEqualTo(java.util.UUID.class);
        assertThat(RefreshToken.class.getDeclaredField("id").getType()).isEqualTo(java.util.UUID.class);
    }
}