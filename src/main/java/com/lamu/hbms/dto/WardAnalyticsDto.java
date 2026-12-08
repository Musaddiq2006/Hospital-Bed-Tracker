package com.lamu.hbms.dto;

public record WardAnalyticsDto(
    Long wardId,
    String wardName,
    int totalBeds,
    int vacantBeds,
    int occupiedBeds,
    long occupancyPercentage,
    String statusColor
) {}
s