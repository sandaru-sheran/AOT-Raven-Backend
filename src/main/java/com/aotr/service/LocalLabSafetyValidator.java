package com.aotr.service;

import com.aotr.exception.BusinessRuleException;
import org.springframework.stereotype.Component;
import java.util.regex.Pattern;

@Component
public class LocalLabSafetyValidator {
    private static final Pattern EXTERNAL_TARGET = Pattern.compile(
            "(?i)(https?://|\\b(?:nmap|masscan|curl|wget|ssh)\\s+(?:[a-z0-9-]+\\.)+[a-z]{2,}|\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b)");

    public void requireLocalOnly(String text) {
        if (text == null || EXTERNAL_TARGET.matcher(text).find())
            throw new BusinessRuleException("Lab instructions must target local-only resources");
    }
}
