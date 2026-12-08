package com.lamu.hbms.dto;

import com.lamu.hbms.model.Role;

public record AuthResponseDto(
    Long id,
    String loginId,
    String fullName,
    Role role,
    String specialization
) 
{}
