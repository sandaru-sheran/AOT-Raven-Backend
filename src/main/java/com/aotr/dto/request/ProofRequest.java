package com.aotr.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProofRequest(
        @Min(4) @Max(5) int quizScore,
        @NotNull Boolean bossPassed,
        @NotNull Boolean audioPassed,
        @NotBlank @Size(max = 2048) String githubProofUrl) {
}
