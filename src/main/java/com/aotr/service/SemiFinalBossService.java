package com.aotr.service;

import com.aotr.client.ai.AiClient;
import com.aotr.client.ai.AiRequest;
import com.aotr.client.ai.AiTier;
import com.aotr.dto.request.SemiFinalPhaseEvidenceRequest;
import com.aotr.dto.response.SemiFinalResponse;
import com.aotr.entity.*;
import com.aotr.exception.BusinessRuleException;
import com.aotr.exception.ResourceNotFoundException;
import com.aotr.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class SemiFinalBossService {
    private static final int EVIDENCE_LIMIT = 4000;
    private final SubjectRepository subjects;
    private final SectionRepository sections;
    private final VerificationRecordRepository verifications;
    private final CareerSkillRepository careerSkills;
    private final SemiFinalBossRepository bosses;
    private final SemiFinalPhaseEvidenceRepository phaseEvidence;
    private final AiClient ai;
    private final SemiFinalClearanceParser parser = new SemiFinalClearanceParser();

    public SemiFinalBossService(SubjectRepository subjects, SectionRepository sections,
                                VerificationRecordRepository verifications,
                                CareerSkillRepository careerSkills, SemiFinalBossRepository bosses,
                                SemiFinalPhaseEvidenceRepository phaseEvidence, AiClient ai) {
        this.subjects = subjects;
        this.sections = sections;
        this.verifications = verifications;
        this.careerSkills = careerSkills;
        this.bosses = bosses;
        this.phaseEvidence = phaseEvidence;
        this.ai = ai;
    }

    @Transactional
    public SemiFinalResponse start(UUID ownerId, UUID subjectId) {
        Subject subject = ownedSubject(ownerId, subjectId);
        Optional<SemiFinalBoss> existing = bosses.findBySubjectId(subjectId);
        if (existing.isPresent()) return response(existing.get());
        requireEligible(ownerId, subjectId);
        return response(bosses.save(new SemiFinalBoss(subject)));
    }

    @Transactional
    public SemiFinalResponse addPhaseEvidence(UUID ownerId, UUID subjectId,
                                              SemiFinalPhaseEvidenceRequest request) {
        Subject subject = ownedSubject(ownerId, subjectId);
        if (request == null || request.phase() == null || request.evidence() == null) {
            throw new BusinessRuleException("Phase and bounded evidence are required");
        }
        SemiFinalBoss boss = bosses.findBySubjectId(subjectId)
                .orElseThrow(() -> new BusinessRuleException("Semi-Final has not been started"));
        if (boss.getStatus() == SemiFinalStatus.CLEARED) {
            return response(boss);
        }
        String evidence = request.evidence().trim();
        if (evidence.isBlank() || evidence.length() > EVIDENCE_LIMIT) {
            throw new BusinessRuleException("Phase evidence is required and bounded");
        }
        SemiFinalPhaseEvidence item = phaseEvidence.findByBossIdAndPhase(boss.getId(), request.phase())
                .map(existing -> {
                    existing.replaceEvidence(evidence);
                    return existing;
                })
                .orElseGet(() -> new SemiFinalPhaseEvidence(boss, request.phase(), evidence));
        phaseEvidence.save(item);
        return response(boss);
    }

    @Transactional
    public SemiFinalResponse evaluate(UUID ownerId, UUID subjectId) {
        Subject subject = ownedSubject(ownerId, subjectId);
        SemiFinalBoss boss = bosses.findBySubjectId(subjectId)
                .orElseThrow(() -> new BusinessRuleException("Semi-Final has not been started"));
        if (boss.getStatus() == SemiFinalStatus.CLEARED) return response(boss);
        requireEligible(ownerId, subjectId);
        List<SemiFinalPhaseEvidence> evidence = phaseEvidence.findAllByBossId(boss.getId());
        EnumMap<SemiFinalPhase, String> byPhase = new EnumMap<>(SemiFinalPhase.class);
        evidence.forEach(item -> byPhase.put(item.getPhase(), item.getEvidence()));
        for (SemiFinalPhase phase : SemiFinalPhase.values()) {
            if (!byPhase.containsKey(phase) || byPhase.get(phase).isBlank()) {
                throw new BusinessRuleException("Evidence is required for every Semi-Final phase");
            }
        }
        String prompt = prompt(subject, byPhase);
        String output = ai.complete(new AiRequest(prompt, AiTier.HEAVY, 256)).output();
        SemiFinalClearanceParser.Clearance clearance = parser.parse(output);
        Instant now = Instant.now();
        if (clearance.passed() && clearance.score() >= 70) {
            boss.clear(clearance.score(), clearance.resultLine(), now);
        } else {
            SemiFinalPhase target = byPhase.entrySet().stream()
                    .min(Comparator.comparingInt(entry -> entry.getValue().length()))
                    .map(Map.Entry::getKey).orElse(SemiFinalPhase.DEFEND);
            boss.fail(clearance.score(), clearance.resultLine(), target,
                    "Penalty Lab: remediate the " + target.name() + " phase and submit stronger bounded evidence.",
                    now);
        }
        return response(boss);
    }

    @Transactional(readOnly = true)
    public SemiFinalResponse get(UUID ownerId, UUID subjectId) {
        Subject subject = ownedSubject(ownerId, subjectId);
        SemiFinalBoss boss = bosses.findBySubjectId(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Semi-Final not found"));
        return response(boss);
    }

    private void requireEligible(UUID ownerId, UUID subjectId) {
        List<Section> subjectSections = sections.findAllBySubjectIdOrderBySectionOrder(subjectId);
        if (subjectSections.isEmpty()) throw new BusinessRuleException("Subject requires Sections");
        for (Section section : subjectSections) {
            VerificationRecord verification = verifications.findBySectionId(section.getId()).orElse(null);
            CareerSkill skill = careerSkills.findByUserIdAndSectionId(ownerId, section.getId()).orElse(null);
            if (!section.isCleared() || verification == null
                    || verification.getState() != VerificationState.VERIFIED_AND_SYNCED
                    || skill == null || !skill.isVerified()) {
                throw new BusinessRuleException("Every Section must have verified evidence before the Semi-Final");
            }
        }
    }

    private Subject ownedSubject(UUID ownerId, UUID subjectId) {
        return subjects.findByIdAndOwnerId(subjectId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
    }

    private SemiFinalResponse response(SemiFinalBoss boss) {
        return SemiFinalResponse.from(boss, phaseEvidence.findAllByBossId(boss.getId()));
    }

    private static String prompt(Subject subject, Map<SemiFinalPhase, String> evidence) {
        StringBuilder prompt = new StringBuilder(
                "AOTR SUBJECT SEMI-FINAL BOSS. Evaluate only the supplied evidence.\n")
                .append("Subject: ").append(subject.getName()).append("\n")
                .append("Six phases are mandatory: DESIGN, BUILD, BREAK, HARDEN, REPORT, DEFEND.\n");
        evidence.forEach((phase, value) -> prompt.append(phase.name()).append(" evidence:\n")
                .append(value).append("\n"));
        return prompt.append("Return exactly one line: SEMI_FINAL_RESULT: score=NN/100 | PASS or FAIL")
                .toString();
    }
}
