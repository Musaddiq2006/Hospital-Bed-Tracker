package com.lamu.hbms.dto;

import jakarta.validation.constraints.NotBlank;

public record ClinicalUpdateRequestDto(
      @NotBlank(message = "Diagnosis is required")
    String diagnosis,

    @NotBlank(message = "Treatment plan is required")
    String treatment,

    String prescription
){}
