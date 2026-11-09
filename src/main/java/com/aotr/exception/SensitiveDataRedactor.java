package com.aotr.exception;

import java.util.regex.Pattern;

public final class SensitiveDataRedactor {

    private static final Pattern BEARER = Pattern.compile("(?i)(bearer\\s+)[^\\s,;]+");
    private static final Pattern KEY_VALUE = Pattern.compile(
            "(?i)(api[-_]?key|token|password|secret|authorization)\\s*[:=]\\s*([^\\s,;]+)");

    private SensitiveDataRedactor() {
    }

    public static String redact(String value) {
        if (value == null) {
            return null;
        }
        String redacted = BEARER.matcher(value).replaceAll("$1[REDACTED]");
        return KEY_VALUE.matcher(redacted).replaceAll("$1=[REDACTED]");
    }
}
