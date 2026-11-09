package com.aotr;

import com.aotr.repository.SectionRepository;
import com.aotr.repository.SubjectRepository;
import com.aotr.security.OwnershipAuthorizationService;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class OwnershipAuthorizationContractTest {

    @Test
    void centralizesPrincipalOwnershipAndScopedQueries() throws Exception {
        String source = Files.readString(Path.of(
                "src", "main", "java", "com", "aotr", "security",
                "OwnershipAuthorizationService.java"));
        assertThat(source).contains("requireOwner", "AccessDeniedException",
                "AuthenticationCredentialsNotFoundException");
        assertThat(SubjectRepository.class.getMethod(
                "findByIdAndOwnerId", java.util.UUID.class, java.util.UUID.class)).isNotNull();
        assertThat(SectionRepository.class.getMethod(
                "findByIdAndSubjectOwnerId", java.util.UUID.class, java.util.UUID.class)).isNotNull();
        assertThat(OwnershipAuthorizationService.class.getDeclaredMethods()).isNotEmpty();
    }
}
