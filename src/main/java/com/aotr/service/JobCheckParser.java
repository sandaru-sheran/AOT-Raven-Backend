package com.aotr.service;

import com.aotr.dto.request.JobCheckRequest;
import com.aotr.exception.BusinessRuleException;
import java.math.BigDecimal;
import java.util.Locale;

/** Validates imported, already-checked postings without retrieving or estimating data. */
public final class JobCheckParser {
    private JobCheckParser() {}

    public static void validate(JobCheckRequest.Posting posting) {
        if (posting.explicitSalary() != null
                && (posting.currency() == null || posting.salaryPeriod() == null)) {
            throw new BusinessRuleException("An explicit salary requires currency and period");
        }
        if (posting.explicitSalary() != null && posting.explicitSalary().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Salary must not be negative");
        }
    }

    public static String normalizeSkill(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
