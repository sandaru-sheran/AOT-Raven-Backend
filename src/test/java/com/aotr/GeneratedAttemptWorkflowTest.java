package com.aotr;

import com.aotr.service.*;
import com.aotr.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class GeneratedAttemptWorkflowTest {
    @Test
    void quizParserRequiresOneAnchoredResultLineAndUsesFourAsClearance() {
        QuizResultParser parser = new QuizResultParser();
        assertThat(parser.parse("QUIZ_RESULT: score=4/5")).isEqualTo(4);
        assertThat(parser.parse("QUIZ_RESULT: score=5/5")).isEqualTo(5);
        assertThatThrownBy(() -> parser.parse("answer\nQUIZ_RESULT: score=5/5"))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> parser.parse("QUIZ_RESULT: score=04/5"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void bossParserRejectsAmbiguousOrDecoratedOutput() {
        BossFightResultParser parser = new BossFightResultParser();
        assertThat(parser.parse("BOSS_RESULT: PASS")).isTrue();
        assertThat(parser.parse("BOSS_RESULT: FAIL")).isFalse();
        assertThatThrownBy(() -> parser.parse("BOSS_RESULT: PASS\nexplanation"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void labSafetyRejectsExternalTargets() {
        LocalLabSafetyValidator validator = new LocalLabSafetyValidator();
        validator.requireLocalOnly("Run the test against localhost and a local container.");
        assertThatThrownBy(() -> validator.requireLocalOnly("nmap example.com"))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> validator.requireLocalOnly("curl https://outside.example"))
                .isInstanceOf(BusinessRuleException.class);
    }
}
