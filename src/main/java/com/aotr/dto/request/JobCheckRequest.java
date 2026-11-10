package com.aotr.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record JobCheckRequest(
        boolean manualOverride,
        @Size(max = 100) @Valid List<Posting> postings) {
    public record Posting(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 200) String company,
            @NotBlank @Size(max = 2048) String sourceUrl,
            @NotNull @PastOrPresent LocalDate sourceDate,
            @NotNull @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal confidence,
            @Pattern(regexp = "[A-Z]{3}") String currency,
            @DecimalMin("0.0") BigDecimal explicitSalary,
            @Pattern(regexp = "YEAR|MONTH|WEEK|DAY") String salaryPeriod,
            @Size(max = 2000) String requiredSkills) {}
}
