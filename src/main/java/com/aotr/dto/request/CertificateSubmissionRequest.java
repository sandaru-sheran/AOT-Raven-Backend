package com.aotr.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CertificateSubmissionRequest(
        @NotBlank @Size(max = 200) String issuer,
        @NotBlank @Size(max = 300) String title,
        @NotNull @PastOrPresent LocalDate issuedOn,
        @NotBlank @Size(max = 500) String scope,
        @NotBlank @Size(max = 2048) String evidenceUrl,
        @NotNull @PositiveOrZero @Max(0) Integer costCents,
        boolean paywall) {
}
