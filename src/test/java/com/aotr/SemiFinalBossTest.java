package com.aotr;

import com.aotr.service.SemiFinalClearanceParser;
import com.aotr.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class SemiFinalBossTest {
    @Test
    void clearanceParserIsStrictAndBoundsScore() {
        SemiFinalClearanceParser parser = new SemiFinalClearanceParser();
        assertThat(parser.parse("SEMI_FINAL_RESULT: score=70/100 | PASS"))
                .extracting(SemiFinalClearanceParser.Clearance::score,
                        SemiFinalClearanceParser.Clearance::passed)
                .containsExactly(70, true);
        assertThat(parser.parse("SEMI_FINAL_RESULT: score=0/100 | FAIL").passed()).isFalse();
        assertThatThrownBy(() -> parser.parse("SEMI_FINAL_RESULT: score=101/100 | PASS"))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> parser.parse("notes\nSEMI_FINAL_RESULT: score=90/100 | PASS"))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> parser.parse("SEMI_FINAL_RESULT: score=070/100 | PASS"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void phasesAreExactlyTheSixSubjectPhases() {
        assertThat(com.aotr.entity.SemiFinalPhase.values())
                .containsExactly(com.aotr.entity.SemiFinalPhase.DESIGN,
                        com.aotr.entity.SemiFinalPhase.BUILD,
                        com.aotr.entity.SemiFinalPhase.BREAK,
                        com.aotr.entity.SemiFinalPhase.HARDEN,
                        com.aotr.entity.SemiFinalPhase.REPORT,
                        com.aotr.entity.SemiFinalPhase.DEFEND);
    }
}
