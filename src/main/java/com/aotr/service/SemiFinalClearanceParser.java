package com.aotr.service;

import com.aotr.exception.BusinessRuleException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SemiFinalClearanceParser {
    private static final Pattern RESULT = Pattern.compile(
            "^SEMI_FINAL_RESULT: score=(0|[1-9]\\d?|100)/100 \\| (PASS|FAIL)$");

    public Clearance parse(String output) {
        if (output == null || output.contains("\r") || output.contains("\n")) {
            throw new BusinessRuleException("Malformed Semi-Final clearance");
        }
        Matcher matcher = RESULT.matcher(output);
        if (!matcher.matches()) throw new BusinessRuleException("Malformed Semi-Final clearance");
        int score = Integer.parseInt(matcher.group(1));
        if (score > 100) throw new BusinessRuleException("Semi-Final score must be between 0 and 100");
        return new Clearance(score, "PASS".equals(matcher.group(2)), output);
    }

    public record Clearance(int score, boolean passed, String resultLine) {}
}
