package com.aotr;

import com.aotr.client.ai.*;
import com.aotr.dto.request.SemiFinalPhaseEvidenceRequest;
import com.aotr.entity.*;
import com.aotr.exception.BusinessRuleException;
import com.aotr.repository.*;
import com.aotr.service.SemiFinalBossService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SemiFinalBossServiceTest {
    private final SubjectRepository subjects = mock(SubjectRepository.class);
    private final SectionRepository sections = mock(SectionRepository.class);
    private final VerificationRecordRepository verifications = mock(VerificationRecordRepository.class);
    private final CareerSkillRepository careerSkills = mock(CareerSkillRepository.class);
    private final SemiFinalBossRepository bosses = mock(SemiFinalBossRepository.class);
    private final SemiFinalPhaseEvidenceRepository phaseEvidence = mock(SemiFinalPhaseEvidenceRepository.class);
    private final AiClient ai = mock(AiClient.class);
    private SemiFinalBossService service;
    private final UUID ownerId = UUID.randomUUID();
    private final UUID subjectId = UUID.randomUUID();
    private Subject subject;
    private Section section;

    @BeforeEach
    void setUp() {
        service = new SemiFinalBossService(subjects, sections, verifications, careerSkills,
                bosses, phaseEvidence, ai);
        subject = new Subject(new UserAccount("learner@example.test", "hash"),
                new Path(PathCode.AI, "AI"), "Secure APIs");
        section = new Section(subject, 1, "api", "API Security");
        section.markCleared();
        when(subjects.findByIdAndOwnerId(subjectId, ownerId)).thenReturn(Optional.of(subject));
        when(sections.findAllBySubjectIdOrderBySectionOrder(subjectId)).thenReturn(List.of(section));
        VerificationRecord verification = new VerificationRecord(section);
        verification.markSynced(java.time.Instant.now());
        when(verifications.findBySectionId(any())).thenReturn(Optional.of(verification));
        CareerSkill skill = new CareerSkill(subject.getOwner(), section, false);
        skill.verify(java.time.Instant.now());
        when(careerSkills.findByUserIdAndSectionId(eq(ownerId), any())).thenReturn(Optional.of(skill));
        when(bosses.findBySubjectId(subjectId)).thenReturn(Optional.empty());
        when(bosses.save(any(SemiFinalBoss.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(phaseEvidence.findAllByBossId(any())).thenReturn(List.of());
    }

    @Test
    void eligibilityRequiresSyncedVerificationAndVerifiedCareerSkill() {
        when(verifications.findBySectionId(any())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.start(ownerId, subjectId))
                .isInstanceOf(BusinessRuleException.class);
        verify(bosses, never()).save(any());
    }

    @Test
    void evaluationRequiresAllSixPhaseEvidence() {
        SemiFinalBoss boss = new SemiFinalBoss(subject);
        when(bosses.findBySubjectId(subjectId)).thenReturn(Optional.of(boss));
        assertThatThrownBy(() -> service.evaluate(ownerId, subjectId))
                .isInstanceOf(BusinessRuleException.class);
        verifyNoInteractions(ai);
    }

    @Test
    void passThresholdClearsAndDuplicateEvaluationIsIdempotent() {
        SemiFinalBoss boss = new SemiFinalBoss(subject);
        when(bosses.findBySubjectId(subjectId)).thenReturn(Optional.of(boss));
        List<SemiFinalPhaseEvidence> evidence = Arrays.stream(SemiFinalPhase.values())
                .map(phase -> new SemiFinalPhaseEvidence(boss, phase, "evidence for " + phase))
                .toList();
        when(phaseEvidence.findAllByBossId(any())).thenReturn(evidence);
        when(ai.complete(any())).thenReturn(new AiResponse(
                "SEMI_FINAL_RESULT: score=70/100 | PASS", AiUsage.unknown(), "test"));

        assertThat(service.evaluate(ownerId, subjectId).status()).isEqualTo("CLEARED");
        service.evaluate(ownerId, subjectId);
        verify(ai, times(1)).complete(any());
    }

    @Test
    void failureProvidesTargetedPenaltyLabWithoutTokenUsage() {
        SemiFinalBoss boss = new SemiFinalBoss(subject);
        when(bosses.findBySubjectId(subjectId)).thenReturn(Optional.of(boss));
        List<SemiFinalPhaseEvidence> evidence = Arrays.stream(SemiFinalPhase.values())
                .map(phase -> new SemiFinalPhaseEvidence(boss, phase, phase == SemiFinalPhase.BREAK
                        ? "x" : "substantial evidence for " + phase))
                .toList();
        when(phaseEvidence.findAllByBossId(any())).thenReturn(evidence);
        when(ai.complete(any())).thenReturn(new AiResponse(
                "SEMI_FINAL_RESULT: score=69/100 | FAIL", AiUsage.unknown(), "test"));

        var result = service.evaluate(ownerId, subjectId);
        assertThat(result.status()).isEqualTo("FAILED");
        assertThat(result.remediationPhase()).isEqualTo("BREAK");
        assertThat(result.remediation()).contains("Penalty Lab");
    }
}
