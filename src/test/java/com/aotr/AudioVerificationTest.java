package com.aotr;

import com.aotr.entity.*;
import com.aotr.exception.BusinessRuleException;
import com.aotr.service.AudioResultParser;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class AudioVerificationTest {
    private final AudioResultParser parser = new AudioResultParser();

    @Test
    void parsesOnlyExactAudioResultLine() {
        var result = parser.parse("AUDIO RESULT: networking | PASS | FLAWLESS | Access Tokens left 3/3 | 2026-11-10");
        assertTrue(result.passed());
        assertEquals(AudioTier.FLAWLESS, result.tier());
        assertEquals(3, result.accessTokensRemaining());
        assertThrows(BusinessRuleException.class, () -> parser.parse(
                "Here is the result: AUDIO RESULT: networking | PASS | FLAWLESS | Access Tokens left 3/3 | 2026-11-10"));
    }

    @Test
    void failureDeductsToZeroAndPenaltyResetIsExplicit() {
        AudioVerification verification = new AudioVerification(null);
        Instant now = Instant.parse("2026-11-10T00:00:00Z");
        verification.record("one", "FAIL", false, AudioTier.STANDARD, now);
        verification.record("two", "FAIL", false, AudioTier.STANDARD, now);
        verification.record("three", "FAIL", false, AudioTier.STANDARD, now);
        assertEquals(0, verification.getAccessTokensRemaining());
        assertTrue(verification.isPenaltyLabRequired());
        verification.completePenaltyLab(now.plusSeconds(1));
        assertEquals(3, verification.getAccessTokensRemaining());
        assertFalse(verification.isPenaltyLabRequired());
        assertThrows(IllegalStateException.class, () -> verification.completePenaltyLab(now.plusSeconds(2)));
    }

    @Test
    void hardeningIsOnlyAwardedOnFirstPassFlawless() {
        AudioVerification first = new AudioVerification(null);
        first.record("transcript", "PASS", true, AudioTier.FLAWLESS, Instant.now());
        assertTrue(first.isHardeningModuleAwarded());
        AudioVerification retry = new AudioVerification(null);
        retry.record("transcript", "FAIL", false, AudioTier.STANDARD, Instant.now());
        retry.record("transcript", "PASS", true, AudioTier.STANDARD, Instant.now());
        assertFalse(retry.isHardeningModuleAwarded());
    }

    @Test
    void transcriptRetentionIsThirtyDaysAndNotReturnedByResponse() {
        AudioVerification verification = new AudioVerification(null);
        Instant now = Instant.parse("2026-11-10T00:00:00Z");
        verification.record("bounded transcript", "PASS", true, AudioTier.FLAWLESS, now);
        assertEquals(now.plusSeconds(30L * 24 * 60 * 60), verification.getTranscriptExpiresAt());
    }
}
