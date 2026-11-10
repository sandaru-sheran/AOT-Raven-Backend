package com.aotr.service;

import com.aotr.entity.AudioTier;
import com.aotr.exception.BusinessRuleException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Strict parser for the one authoritative audio result line. */
public final class AudioResultParser {
    private static final Pattern FORMAT = Pattern.compile(
            "^AUDIO RESULT: (.+) \\| (PASS|FAIL) \\| (FLAWLESS|STANDARD) \\| Access Tokens left ([0-3])/3 \\| (\\d{4}-\\d{2}-\\d{2})$");

    public AudioResult parse(String line) {
        if (line == null) throw new BusinessRuleException("Malformed audio result line");
        Matcher m = FORMAT.matcher(line);
        if (!m.matches()) throw new BusinessRuleException("Malformed audio result line");
        try {
            LocalDate date = LocalDate.parse(m.group(5));
            return new AudioResult(m.group(1), "PASS".equals(m.group(2)),
                    AudioTier.valueOf(m.group(3)), Integer.parseInt(m.group(4)), date);
        } catch (RuntimeException ex) {
            throw new BusinessRuleException("Malformed audio result line");
        }
    }

    public record AudioResult(String section, boolean passed, AudioTier tier,
                              int accessTokensRemaining, LocalDate date) {}
}
