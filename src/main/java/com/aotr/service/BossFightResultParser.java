package com.aotr.service;

import com.aotr.exception.BusinessRuleException;
import java.util.regex.Pattern;

public final class BossFightResultParser {
    private static final Pattern FORMAT = Pattern.compile("^BOSS_RESULT: (PASS|FAIL)$");

    public boolean parse(String line) {
        if (line == null || !FORMAT.matcher(line).matches())
            throw new BusinessRuleException("Malformed boss result line");
        return line.endsWith("PASS");
    }
}
