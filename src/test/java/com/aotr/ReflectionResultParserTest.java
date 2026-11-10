package com.aotr;

import com.aotr.service.ReflectionResultParser;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ReflectionResultParserTest {
    private final ReflectionResultParser parser = new ReflectionResultParser();

    @Test
    void parsesExactlyTwoReflectionBullets() {
        var result = parser.parseReflection("""
                REFLECTION RESULT: API authentication | 2026-11-09
                CV_BULLET_1: Implemented secure JWT authentication.
                CV_BULLET_2: Added ownership-scoped API authorization.
                """);
        assertThat(result.bulletOne()).contains("JWT");
        assertThat(result.bulletTwo()).contains("authorization");
    }

    @Test
    void rejectsMalformedOrDuplicateReflectionBullets() {
        assertThatThrownBy(() -> parser.parseReflection("""
                REFLECTION RESULT: API authentication | 2026-11-09
                CV_BULLET_1: Same bullet
                CV_BULLET_2: Same bullet
                """)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> parser.parseBounty(
                "BOUNTY RESULT: API | score 101/100 | 2026-11-09 | postmortem: report.md\nx\ny"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
