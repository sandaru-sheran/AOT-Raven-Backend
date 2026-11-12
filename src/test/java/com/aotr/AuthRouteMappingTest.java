package com.aotr;

import com.aotr.config.JwtProperties;
import com.aotr.controller.AuthController;
import com.aotr.dto.response.AuthResponse;
import com.aotr.service.AuthService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthRouteMappingTest {

    @Test
    void registrationPostIsMappedToAuthController() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new AuthController(mock(AuthService.class), mock(JwtProperties.class))).build();
        var mapping = mvc.getDispatcherServlet().getWebApplicationContext()
                .getBean(RequestMappingHandlerMapping.class);
        var request = new MockHttpServletRequest(HttpMethod.POST.name(), "/api/v1/auth/register");

        var handler = mapping.getHandler(request);

        assertThat(handler).isNotNull();
        assertThat(handler.getHandler()).isInstanceOf(HandlerMethod.class);
        assertThat(((HandlerMethod) handler.getHandler()).getBeanType()).isEqualTo(AuthController.class);
        assertThat(((HandlerMethod) handler.getHandler()).getMethod().getName()).isEqualTo("register");
    }

    @Test
    void refreshReadsHttpOnlyCookieAndSetsRotatedCookiesWithoutRequestBody() throws Exception {
        AuthService authService = mock(AuthService.class);
        JwtProperties jwtProperties = mock(JwtProperties.class);
        when(jwtProperties.getRefreshTokenTtl()).thenReturn(Duration.ofDays(30));
        when(authService.refresh(eq("refresh-cookie-value"))).thenReturn(new AuthResponse(
                "rotated-access-token",
                "rotated-refresh-token",
                Instant.now().plusSeconds(900)
        ));
        var mvc = MockMvcBuilders.standaloneSetup(new AuthController(authService, jwtProperties)).build();

        var result = mvc.perform(post("/api/v1/auth/refresh")
                        .cookie(new Cookie("aotr_refresh_token", "refresh-cookie-value")))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getResponse().getHeaders("Set-Cookie"))
                .anySatisfy(value -> assertThat(value).contains("aotr_access_token=rotated-access-token"))
                .anySatisfy(value -> assertThat(value).contains("aotr_refresh_token=rotated-refresh-token"));

        verify(authService).refresh("refresh-cookie-value");
    }
}
