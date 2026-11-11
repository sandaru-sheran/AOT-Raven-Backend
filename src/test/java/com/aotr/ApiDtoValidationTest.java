package com.aotr;

import com.aotr.dto.request.*;
import com.aotr.entity.SubjectPathPlacement;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiDtoValidationTest {
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void rejectsInvalidBoundaryValues() {
        assertThat(VALIDATOR.validate(new RegisterRequest("not-an-email", "short"))).isNotEmpty();
        assertThat(VALIDATOR.validate(new SubjectRequest("", null, null, -1, null))).isNotEmpty();
        assertThat(VALIDATOR.validate(new ProofRequest(3, null, true, "not-a-url"))).isNotEmpty();
        assertThat(VALIDATOR.validate(new SectionPackImportRequest(" "))).isNotEmpty();
    }

    @Test
    void acceptsBoundedValidValues() {
        assertThat(VALIDATOR.validate(new RegisterRequest(
                "learner@example.test", "long-enough-password"))).isEmpty();
        assertThat(VALIDATOR.validate(new SubjectRequest(
                "Subject", "Fusion", "STANDARD", 20, SubjectPathPlacement.OUTSIDE))).isEmpty();
        assertThat(VALIDATOR.validate(new ProofRequest(
                5, true, true, "https://github.com/example/project"))).isEmpty();
    }
}
