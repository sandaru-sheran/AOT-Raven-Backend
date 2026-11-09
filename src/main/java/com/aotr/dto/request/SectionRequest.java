package com.aotr.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SectionRequest(
        @Min(1) int sectionOrder,
        @NotBlank @Size(max = 160) String skillKey,
        @NotBlank @Size(max = 200) String skillName) {
}
