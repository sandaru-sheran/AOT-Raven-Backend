package com.aotr;

import com.aotr.controller.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class FrontendRouteMappingTest {

    @Test
    void frontendGetRoutesResolveToControllers() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(
                mock(CurriculumController.class), mock(CareerSheetController.class),
                mock(EncounterController.class), mock(PortfolioSyncStatusController.class),
                mock(CertificateController.class), mock(JobCheckController.class),
                mock(RavenCoreController.class)).build();
        var mapping = mvc.getDispatcherServlet().getWebApplicationContext()
                .getBean(RequestMappingHandlerMapping.class);
        Map<String, Class<?>> routes = Map.of(
                "/api/v1/curriculum/paths", CurriculumController.class,
                "/api/v1/curriculum/subjects", CurriculumController.class,
                "/api/v1/career-sheet/skills", CareerSheetController.class,
                "/api/v1/encounters/due", EncounterController.class,
                "/api/v1/portfolio-sync/status", PortfolioSyncStatusController.class,
                "/api/v1/certificates/evidence", CertificateController.class,
                "/api/v1/job-check/latest", JobCheckController.class,
                "/api/v1/raven-core", RavenCoreController.class);

        for (var route : routes.entrySet()) {
            var handler = mapping.getHandler(new MockHttpServletRequest(HttpMethod.GET.name(), route.getKey()));
            assertThat(handler).as(route.getKey()).isNotNull();
            assertThat(handler.getHandler()).as(route.getKey()).isInstanceOf(HandlerMethod.class);
            assertThat(((HandlerMethod) handler.getHandler()).getBeanType())
                    .as(route.getKey()).isEqualTo(route.getValue());
        }
    }
}