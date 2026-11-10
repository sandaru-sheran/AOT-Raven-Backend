package com.aotr.dto.request;

import com.aotr.entity.SemiFinalPhase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SemiFinalPhaseEvidenceRequest(
        @NotNull SemiFinalPhase phase,
        @NotBlank @Size(max = 4000) String evidence) {}
