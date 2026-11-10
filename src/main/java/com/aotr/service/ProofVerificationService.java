package com.aotr.service;

import com.aotr.dto.request.ProofRequest;
import com.aotr.dto.response.VerificationResponse;
import com.aotr.entity.VerificationRecord;
import com.aotr.exception.BusinessRuleException;
import com.aotr.exception.ResourceNotFoundException;
import com.aotr.repository.SectionRepository;
import com.aotr.repository.VerificationRecordRepository;
import com.aotr.security.SafeUrlPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProofVerificationService {
    private final SectionRepository sections;
    private final VerificationRecordRepository verifications;
    private final SafeUrlPolicy urls;

    public ProofVerificationService(SectionRepository sections,
                                    VerificationRecordRepository verifications,
                                    SafeUrlPolicy urls) {
        this.sections = sections;
        this.verifications = verifications;
        this.urls = urls;
    }

    @Transactional
    public VerificationResponse checkProof(UUID ownerId, UUID sectionId, ProofRequest request) {
        var section = sections.findByIdAndSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        if (request.quizScore() < 4 || !request.bossPassed() || !request.audioPassed()) {
            throw new BusinessRuleException("All proof requirements must pass before clearance");
        }
        urls.requirePublicHttpUrl(request.githubProofUrl());
        var existing = verifications.findBySectionId(sectionId);
        if (existing.isPresent()) return VerificationResponse.from(existing.get());
        VerificationRecord record = verifications.save(new VerificationRecord(section));
        section.markCleared();
        return VerificationResponse.from(record);
    }

    @Transactional(readOnly = true)
    public VerificationResponse get(UUID ownerId, UUID sectionId) {
        sections.findByIdAndSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        return verifications.findBySectionId(sectionId).map(VerificationResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Verification not found"));
    }
}
