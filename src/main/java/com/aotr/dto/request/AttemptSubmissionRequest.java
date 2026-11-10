package com.aotr.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AttemptSubmissionRequest(@NotBlank @Size(max = 512) String resultLine) {}
