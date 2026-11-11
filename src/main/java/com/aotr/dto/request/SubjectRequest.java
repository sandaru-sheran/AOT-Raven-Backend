package com.aotr.dto.request;

import com.aotr.entity.SubjectPathPlacement;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubjectRequest(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 160) String fusion,
        @Size(max = 32) String difficulty,
        @Min(0) @Max(10000) Integer studyHours,
        SubjectPathPlacement pathPlacement) {
}
