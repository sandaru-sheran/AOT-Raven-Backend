package com.aotr.service;

import com.aotr.client.ai.*;
import com.aotr.dto.request.AudioVerificationRequest;
import com.aotr.dto.response.AudioVerificationResponse;
import com.aotr.entity.*;
import com.aotr.exception.*;
import com.aotr.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
public class AudioVerificationService {
    private static final int TRANSCRIPT_LIMIT = 12000;
    private final SectionRepository sections;
    private final AudioVerificationRepository verifications;
    private final AiClient ai;
    private final AudioResultParser parser = new AudioResultParser();

    public AudioVerificationService(SectionRepository sections, AudioVerificationRepository verifications,
                                    AiClient ai) {
        this.sections = sections;
        this.verifications = verifications;
        this.ai = ai;
    }

    @Transactional
    public AudioVerificationResponse verify(UUID ownerId, UUID sectionId, AudioVerificationRequest request) {
        Section section = sections.findByIdAndSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        if (section.isCleared()) throw new BusinessRuleException("Section is already cleared");
        AudioVerification verification = verifications.findBySectionIdAndSectionSubjectOwnerId(sectionId, ownerId)
                .orElseGet(() -> new AudioVerification(section));
        verification.deleteExpiredTranscript(Instant.now());
        if (verification.isPassed())
            throw new BusinessRuleException("Audio verification already passed");
        if (verification.isPenaltyLabRequired())
            throw new BusinessRuleException("Penalty Lab is required before resetting Access Tokens");
        String transcript = request.transcript();
        if (transcript.length() > TRANSCRIPT_LIMIT)
            throw new BusinessRuleException("Transcript is too large");

        String prompt = "Evaluate this bounded transcript for Audio Verification. Do not accept raw audio. "
                + "Grade five rubric points and require Point 5 (the Boss Fight walkthrough: how the learner "
                + "built, broke/exploited, and fixed the local lab) to be HIT. Pass requires at least four HIT "
                + "points and Point 5 HIT. Return only the exact final line format: "
                + "AUDIO RESULT: [section] | PASS or FAIL | FLAWLESS or STANDARD | Access Tokens left [X/3] | [YYYY-MM-DD]\n"
                + transcript;
        String output = ai.complete(new AiRequest(prompt, AiTier.STANDARD, 512)).output();
        AudioResultParser.AudioResult result = parser.parse(output);
        int expectedTokens = result.passed()
                ? verification.getAccessTokensRemaining()
                : Math.max(0, verification.getAccessTokensRemaining() - 1);
        AudioTier expectedTier = result.passed() && verification.getAccessTokensRemaining() == AudioVerification.MAX_TOKENS
                ? AudioTier.FLAWLESS : AudioTier.STANDARD;
        if (result.accessTokensRemaining() != expectedTokens || result.tier() != expectedTier)
            throw new BusinessRuleException("Audio result does not match server token state");

        verification.record(transcript, output, result.passed(), expectedTier, Instant.now());
        return AudioVerificationResponse.from(verifications.save(verification));
    }

    @Transactional
    public AudioVerificationResponse completePenaltyLab(UUID ownerId, UUID sectionId) {
        AudioVerification verification = verifications.findBySectionIdAndSectionSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Audio verification not found"));
        if (!verification.isPenaltyLabRequired())
            throw new BusinessRuleException("Penalty Lab is not required");
        verification.completePenaltyLab(Instant.now());
        return AudioVerificationResponse.from(verification);
    }

    @Transactional
    public AudioVerificationResponse get(UUID ownerId, UUID sectionId) {
        AudioVerification verification = verifications.findBySectionIdAndSectionSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Audio verification not found"));
        verification.deleteExpiredTranscript(Instant.now());
        return AudioVerificationResponse.from(verification);
    }
}
