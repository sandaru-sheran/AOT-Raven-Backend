package com.aotr.dto.request;

import jakarta.validation.constraints.Size;

public record AttemptGenerationRequest(@Size(max = 2000) String approvedContext) {}
