package com.aotr.service;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ReflectionResultParser {
    private static final Pattern REFLECTION = Pattern.compile(
            "^REFLECTION RESULT: (\\S(?:.*?)) \\| (\\d{4}-\\d{2}-\\d{2})$");
    private static final Pattern BULLET = Pattern.compile("^CV_BULLET_([12]): (\\S(?:.*))$");
    private static final Pattern BOUNTY = Pattern.compile(
            "^BOUNTY RESULT: (\\S(?:.*?)) \\| score (\\d{1,3})/100 \\| (\\d{4}-\\d{2}-\\d{2}) \\| postmortem: (\\S+)$");

    public ReflectionResult parseReflection(String text) {
        String[] lines = lines(text);
        Matcher result = REFLECTION.matcher(lines[0]);
        if (!result.matches()) throw invalid("Reflection result must start with the exact result line");
        LocalDate date = parseDate(result.group(2));
        Matcher first = BULLET.matcher(lines[1]);
        Matcher second = BULLET.matcher(lines[2]);
        if (!first.matches() || !"1".equals(first.group(1))
                || !second.matches() || !"2".equals(second.group(1))) {
            throw invalid("Reflection must contain CV_BULLET_1 followed by CV_BULLET_2");
        }
        String bulletOne = cleanBullet(first.group(2));
        String bulletTwo = cleanBullet(second.group(2));
        if (bulletOne.equals(bulletTwo)) throw invalid("Reflection bullets must be distinct");
        return new ReflectionResult(result.group(1), date, bulletOne, bulletTwo);
    }

    public BountyResult parseBounty(String text) {
        String[] lines = lines(text);
        Matcher result = BOUNTY.matcher(lines[0]);
        if (!result.matches()) throw invalid("Bounty result must use the exact result format");
        int score = Integer.parseInt(result.group(2));
        if (score > 100) throw invalid("Bounty score must be between 0 and 100");
        return new BountyResult(result.group(1), score, parseDate(result.group(3)), result.group(4));
    }

    private static String[] lines(String text) {
        if (text == null || text.contains("\r")) throw invalid("Result must use LF line endings");
        String[] lines = text.stripTrailing().split("\n", -1);
        if (lines.length != 3 || lines[0].isBlank() || lines[1].isBlank() || lines[2].isBlank()) {
            throw invalid("Result must contain exactly three non-empty lines");
        }
        return lines;
    }

    private static String cleanBullet(String value) {
        String bullet = value.trim();
        if (bullet.length() > 500 || bullet.contains("\n")
                || bullet.matches(".*\\[(?:insert|replace|prompt|system).*")) {
            throw invalid("CV bullet is invalid");
        }
        return bullet;
    }

    private static LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value);
        } catch (RuntimeException exception) {
            throw invalid("Result date is invalid");
        }
    }

    private static IllegalArgumentException invalid(String message) {
        return new IllegalArgumentException(message);
    }

    public record ReflectionResult(String section, LocalDate date, String bulletOne, String bulletTwo) {}
    public record BountyResult(String section, int score, LocalDate date, String postmortem) {}
}
