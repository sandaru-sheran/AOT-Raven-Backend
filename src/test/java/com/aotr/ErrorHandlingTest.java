package com.aotr;

import com.aotr.exception.AuthenticationFailureException;
import com.aotr.exception.GlobalExceptionHandler;
import com.aotr.exception.SensitiveDataRedactor;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorHandlingTest {

    @Test
    void authenticationFailureUsesGenericMessage() {
        assertThat(new AuthenticationFailureException())
                .hasMessage("Login incorrect");
    }

    @Test
    void redactorRemovesCredentialsFromDiagnosticText() {
        String result = SensitiveDataRedactor.redact(
                "Authorization: Bearer abc123 api-key=secret password=hunter2");

        assertThat(result).doesNotContain("abc123", "secret", "hunter2")
                .contains("[REDACTED]");
    }

    @Test
    void correlationIdIsAvailableToErrorResponses() {
        HttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(com.aotr.exception.CorrelationIdFilter.ATTRIBUTE_NAME, "request-42");

        var response = new GlobalExceptionHandler().authentication(
                new AuthenticationFailureException(), request);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().correlationId()).isEqualTo("request-42");
        assertThat(response.getBody().message()).isEqualTo("Login incorrect");
    }
}
