package com.aotr;

import com.aotr.config.JwtProperties;
import com.aotr.controller.AuthController;
import com.aotr.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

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
}