package com.lamu.hbms.dto;

import com.lamu.hbms.model.GenderEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdmissionRequestDto(
    @NotBlank(message = "Full name is required")
    String fullName,

    @NotNull(message = "Age is required")
    @Min(value = 0, message = "Age cannot be negative")
    Integer age,

    @NotNull(message = "Gender is required")
    GenderEnum gender,

    @NotBlank(message = "Contact number is required")
    String contactNumber,

    @NotBlank(message = "Address is required")
    String address,

    @NotBlank(message = "Reason for visit is required")
    String reasonForVisit,

    @NotNull(message = "Ward ID is required")
    Long wardId,

    @NotNull(message = "Doctor ID is required")
    Long doctorId
) {}
