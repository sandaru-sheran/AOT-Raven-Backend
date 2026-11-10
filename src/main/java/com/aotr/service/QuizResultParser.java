package com.aotr.service;

import com.aotr.exception.BusinessRuleException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses the only accepted quiz evidence line; surrounding prose is rejected. */
public final class QuizResultParser {
    private static final Pattern FORMAT = Pattern.compile("^QUIZ_RESULT: score=(\\d)/(5)$");

    public int parse(String line) {
        if (line == null) throw new BusinessRuleException("Malformed quiz result line");
        Matcher matcher = FORMAT.matcher(line);
        if (!matcher.matches()) throw new BusinessRuleException("Malformed quiz result line");
        int score = Integer.parseInt(matcher.group(1));
        if (score < 0 || score > 5) throw new BusinessRuleException("Quiz score is out of range");
        return score;
    }
}
