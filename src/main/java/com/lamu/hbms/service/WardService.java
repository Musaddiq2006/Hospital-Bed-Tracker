package com.lamu.hbms.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import com.lamu.hbms.dto.WardAnalyticsDto;
import com.lamu.hbms.exception.ResourceNotFoundException;
import com.lamu.hbms.model.Ward;
import com.lamu.hbms.repository.WardRepo;

@Service
public class WardService {
    private final WardRepo wardRepo;

    public WardService(WardRepo wardRepo) {
        this.wardRepo = wardRepo;
    }

    public List<Ward> getAllWards() {
        return wardRepo.findAll();
    }

    public Ward createWard(Ward ward) {
    if (ward.getTotalBeds() <= 0) {
        throw new IllegalArgumentException("Total beds must be at least 1");
    }
    ward.setVacantBeds(ward.getTotalBeds());
    return wardRepo.save(ward);
    }


    public void deleteWard(Long id) {
        if (!wardRepo.existsById(id)) {
            throw new ResourceNotFoundException("Ward not found with ID: " + id);
        }
        wardRepo.deleteById(id);
    }

    public List<WardAnalyticsDto> getWardAnalytics() {
        List<Ward> wards = wardRepo.findAll();
        List<WardAnalyticsDto> analyticsList = new ArrayList<>();

        for (Ward ward : wards) {
            analyticsList.add(mapToWardAnalyticsDto(ward));
        }
        return analyticsList;
    }

    private WardAnalyticsDto mapToWardAnalyticsDto(Ward ward) {
        int total = ward.getTotalBeds();
        int vacant = ward.getVacantBeds();
        int occupied = Math.max(0, total - vacant);
        long percentage = (total > 0) ? Math.round((occupied * 100.0) / total) : 0L;

        String statusColor;
        if (percentage < 70) {
            statusColor = "GREEN";
        } else if (percentage < 90) {
            statusColor = "ORANGE";
        } else {
            statusColor = "RED";
        }

        return new WardAnalyticsDto(
                ward.getId(),
                ward.getName(),
                total,
                vacant,
                occupied,
                percentage,
                statusColor
        );
    }
}
