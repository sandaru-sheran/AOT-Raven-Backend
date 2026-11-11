package com.aotr;

import com.aotr.service.impl.AuthServiceImpl;
import com.aotr.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AotrApplicationContextTest {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping mappings;


    @MockBean
    private AuthServiceImpl authService;

    @MockBean
    private UserAccountRepository users;

    @MockBean
    private RefreshTokenRepository refreshTokens;

    @MockBean
    private PathRepository paths;

    @MockBean
    private SubjectRepository subjects;

    @MockBean
    private SectionRepository sections;

    @MockBean
    private SourcePackRepository sourcePacks;

    @MockBean
    private SourceEntryRepository sourceEntries;

    @MockBean
    private VerificationRecordRepository verifications;

    @MockBean
    private CareerSkillRepository careerSkills;

    @MockBean
    private CertificateRecordRepository certificates;

    @MockBean
    private RandomEncounterRepository encounters;

    @MockBean
    private PortfolioSyncOutboxRepository outbox;

    @MockBean
    private JobCheckRecordRepository jobChecks;

    @MockBean
    private GeneratedAttemptRepository attempts;

    @MockBean
    private AudioVerificationRepository audio;

    @MockBean
    private ReflectionRecordRepository reflections;

    @MockBean
    private SemiFinalBossRepository semiFinals;

    @MockBean
    private SemiFinalPhaseEvidenceRepository semiFinalEvidence;

    @MockBean
    private RavenCoreOperationRepository ravenCore;

    @MockBean
    private RavenCorePhaseEvidenceRepository ravenEvidence;

    @MockBean
    private RavenCorePackProvenanceRepository ravenProvenance;

    @MockBean
    private UserPreferencesRepository preferences;

    @Test
    void contextLoads() {
    }

    @Test
    void frontendGetRoutesAreRegistered() {
        List<String> routes = List.of(
                "/api/v1/curriculum/paths",
                "/api/v1/curriculum/subjects",
                "/api/v1/career-sheet/skills",
                "/api/v1/encounters/due",
                "/api/v1/portfolio-sync/status",
                "/api/v1/certificates/evidence",
                "/api/v1/job-check/latest",
                "/api/v1/raven-core");

        for (String route : routes) {
            assertThat(mappings.getHandlerMethods().keySet())
                    .as("GET " + route)
                    .anyMatch(mapping -> mapping.getMethodsCondition().getMethods().contains(RequestMethod.GET)
                            && mapping.getPatternValues().contains(route));
        }
    }

}
