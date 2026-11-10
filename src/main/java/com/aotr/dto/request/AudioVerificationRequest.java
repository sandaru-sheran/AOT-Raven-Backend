package com.aotr.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AudioVerificationRequest(@NotBlank @Size(max = 12000) String transcript) {}
