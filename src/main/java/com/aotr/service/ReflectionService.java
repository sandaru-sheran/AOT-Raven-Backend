package com.aotr.service;

import com.aotr.dto.response.ReflectionResponse;
import com.aotr.entity.ReflectionRecord;
import com.aotr.entity.VerificationRecord;
import com.aotr.exception.BusinessRuleException;
import com.aotr.exception.ResourceNotFoundException;
import com.aotr.repository.ReflectionRecordRepository;
import com.aotr.repository.CareerSkillRepository;
import com.aotr.repository.PortfolioSyncOutboxRepository;
import com.aotr.repository.VerificationRecordRepository;
import com.aotr.entity.CareerSkill;
import com.aotr.entity.PortfolioSyncOutbox;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;

@Service
public class ReflectionService {
    private final VerificationRecordRepository verifications;
    private final ReflectionRecordRepository reflections;
    private final ReflectionResultParser parser;
    private final CareerSkillRepository careerSkills;
    private final PortfolioSyncOutboxRepository outbox;
    private final ObjectMapper objectMapper;

    public ReflectionService(VerificationRecordRepository verifications,
                             ReflectionRecordRepository reflections,
                             ReflectionResultParser parser, CareerSkillRepository careerSkills,
                             PortfolioSyncOutboxRepository outbox, ObjectMapper objectMapper) {
        this.verifications = verifications;
        this.reflections = reflections;
        this.parser = parser;
        this.careerSkills = careerSkills;
        this.outbox = outbox;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ReflectionResponse submit(UUID ownerId, UUID verificationId, String result) {
        VerificationRecord verification = verifications.findById(verificationId)
                .filter(record -> record.getSection().getSubject().getOwner().getId().equals(ownerId))
                .orElseThrow(() -> new ResourceNotFoundException("Verification not found"));
        if (verification.getState().name().equals("VERIFIED_AND_SYNCED")) {
            return reflections.findByVerificationId(verificationId).map(ReflectionResponse::from)
                    .orElseThrow(() -> new BusinessRuleException("Verified proof has no reflection"));
        }
        ReflectionResultParser.ReflectionResult parsed = parser.parseReflection(result);
        if (reflections.findByVerificationId(verificationId).isPresent()) {
            throw new BusinessRuleException("Reflection already submitted");
        }
        ReflectionResponse response = ReflectionResponse.from(reflections.save(
                new com.aotr.entity.ReflectionRecord(verification, parsed.bulletOne(), parsed.bulletTwo())));
        Instant now = Instant.now();
        verification.markSynced(now);
        CareerSkill skill = careerSkills.findByUserIdAndSectionId(ownerId,
                        verification.getSection().getId())
                .orElseGet(() -> careerSkills.save(new CareerSkill(
                        verification.getSection().getSubject().getOwner(),
                        verification.getSection(), false)));
        skill.verify(now);
        String key = "skill:" + verification.getId();
        if (!outbox.existsByIdempotencyKey(key)) {
            try {
                String payload = objectMapper.writeValueAsString(Map.of(
                        "skillName", verification.getSection().getSkillName(),
                        "path", verification.getSection().getSubject().getPath().getCode().name(),
                        "verificationStatus", "VERIFIED",
                        "clearedDate", parsed.date().toString(),
                        "cvBullets", java.util.List.of(parsed.bulletOne(), parsed.bulletTwo())));
                outbox.save(new PortfolioSyncOutbox(verification.getSection().getSubject().getOwner(),
                        key, payload, now));
            } catch (java.io.IOException exception) {
                throw new IllegalStateException("Could not prepare sync payload", exception);
            }
        }
        return response;
    }

    @Transactional(readOnly = true)
    public ReflectionResponse get(UUID ownerId, UUID verificationId) {
        VerificationRecord verification = verifications.findById(verificationId)
                .filter(record -> record.getSection().getSubject().getOwner().getId().equals(ownerId))
                .orElseThrow(() -> new ResourceNotFoundException("Verification not found"));
        return reflections.findByVerificationId(verification.getId()).map(ReflectionResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Reflection not found"));
    }
}
