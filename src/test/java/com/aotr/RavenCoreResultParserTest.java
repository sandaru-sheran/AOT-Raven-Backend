package com.aotr;

import com.aotr.service.RavenCoreResultParser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RavenCoreResultParserTest {
    private final RavenCoreResultParser parser = new RavenCoreResultParser();

    @Test void parsesOnlyAnchoredBoundedResult() {
        RavenCoreResultParser.Result result =
                parser.parse("RAVEN_CORE_RESULT: score=70/100 | PASS");
        assertEquals(70, result.score());
        assertTrue(result.passed());
        assertThrows(IllegalArgumentException.class,
                () -> parser.parse("prefix RAVEN_CORE_RESULT: score=70/100 | PASS"));
        assertThrows(IllegalArgumentException.class,
                () -> parser.parse("RAVEN_CORE_RESULT: score=101/100 | PASS"));
        assertThrows(IllegalArgumentException.class,
                () -> parser.parse("RAVEN_CORE_RESULT: score=70/100 | PASS\n"));
    }

    @Test void passBelowThresholdRemainsNotClearable() {
        RavenCoreResultParser.Result result =
                parser.parse("RAVEN_CORE_RESULT: score=69/100 | PASS");
        assertTrue(result.passed());
        assertTrue(result.score() < 70);
    }
}
