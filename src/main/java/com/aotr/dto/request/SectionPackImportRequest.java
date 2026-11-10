package com.aotr.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SectionPackImportRequest(
        @NotBlank @Size(max = 200000) String content) {
}
