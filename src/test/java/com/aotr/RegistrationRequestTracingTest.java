package com.aotr;

import com.aotr.config.WebSecurityProperties;
import com.aotr.exception.CorrelationIdFilter;
import com.aotr.security.RateLimitFilter;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistrationRequestTracingTest {

    @Test
    void correlationIdIsAvailableWhenDownstreamFilterFails() {
        var request = registrationRequest();
        var response = new MockHttpServletResponse();
        assertThatThrownBy(() -> new CorrelationIdFilter().doFilter(request, response,
                (req, res) -> {
                    assertThat(req.getAttribute(CorrelationIdFilter.ATTRIBUTE_NAME)).isNotNull();
                    throw new ServletException("downstream failure");
                })).isInstanceOf(ServletException.class);
        assertThat(response.getHeader(CorrelationIdFilter.HEADER_NAME))
                .isEqualTo(CorrelationIdFilter.currentId(request));
    }

    @Test
    void rateLimiterRejectsBeforeControllerWithCorrelationId() throws ServletException, IOException {
        var properties = new WebSecurityProperties();
        properties.setAuthenticationRequestsPerMinute(0);
        var request = registrationRequest();
        var response = new MockHttpServletResponse();
        var downstream = new MockFilterChain();

        new CorrelationIdFilter().doFilter(request, response,
                (req, res) -> new RateLimitFilter(properties).doFilter(req, res, downstream));

        assertThat(response.getStatus()).isEqualTo(429);
        assertThat(response.getHeader(CorrelationIdFilter.HEADER_NAME)).isNotBlank();
        assertThat(downstream.getRequest()).isNull();
    }

    private MockHttpServletRequest registrationRequest() {
        return new MockHttpServletRequest("POST", "/api/v1/auth/register");
    }
}