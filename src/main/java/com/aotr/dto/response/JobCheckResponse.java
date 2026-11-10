package com.aotr.dto.response;

import com.aotr.entity.JobCheckRecord;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record JobCheckResponse(UUID id, String status, Instant checkedAt, boolean manualOverride,
                               String sourceUrl, LocalDate sourceDate, BigDecimal confidence,
                               String lowestSalary, int postingCount) {
    public static JobCheckResponse from(JobCheckRecord value) {
        String salary = value.getPostings().stream()
                .filter(p -> p.getExplicitSalary() != null)
                .sorted((a,b) -> a.getExplicitSalary().compareTo(b.getExplicitSalary()))
                .findFirst().map(p -> p.getCurrency() + " " + p.getExplicitSalary()
                        + (p.getSalaryPeriod() == null ? "" : "/" + p.getSalaryPeriod().toLowerCase()))
                .orElse(null);
        return new JobCheckResponse(value.getId(), value.getStatus().name(), value.getCheckedAt(),
                value.isManualOverride(), value.getSourceUrl(), value.getSourceCheckedOn(),
                value.getConfidence(), salary, value.getPostings().size());
    }
}
