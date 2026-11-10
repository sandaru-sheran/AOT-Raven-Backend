package com.aotr;

import com.aotr.exception.AuthenticationFailureException;
import com.aotr.exception.GlobalExceptionHandler;
import com.aotr.exception.SensitiveDataRedactor;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.resource.NoResourceFoundException;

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

    @Test
    void unmappedRegistrationReturnsNotFoundInsteadOfInternalError() {
        var request = new MockHttpServletRequest("POST", "/api/v1/auth/register");
        request.setAttribute(com.aotr.exception.CorrelationIdFilter.ATTRIBUTE_NAME, "request-43");

        var response = new GlobalExceptionHandler().noResource(
                new NoResourceFoundException(HttpMethod.POST, "/api/v1/auth/register"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(response.getBody().correlationId()).isEqualTo("request-43");
    }
}
