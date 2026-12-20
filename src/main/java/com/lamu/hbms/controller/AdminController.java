package com.lamu.hbms.controller;

import com.lamu.hbms.dto.WardAnalyticsDto;
import com.lamu.hbms.model.Ward;
import com.lamu.hbms.service.PatientService;
import com.lamu.hbms.service.WardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final WardService wardService;
    private final PatientService patientService;

    public AdminController(WardService wardService, PatientService patientService) {
        this.wardService = wardService;
        this.patientService = patientService;
    }
    @GetMapping("/analytics")
    public ResponseEntity<List<WardAnalyticsDto>> getWardAnalytics() {
        return ResponseEntity.ok(wardService.getWardAnalytics());
    }

    @PostMapping("/wards")
    public ResponseEntity<Ward> createWard(@RequestBody Ward ward) {
        Ward saved = wardService.createWard(ward);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/wards/{id}")
    public ResponseEntity<Void> deleteWard(@PathVariable Long id) {
        wardService.deleteWard(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/import-csv")
    public ResponseEntity<Map<String, String>> importCsv(@RequestParam("file") MultipartFile file) {
        patientService.importCsv(file);
        return ResponseEntity.ok(Map.of("message", "CSV imported successfully"));
    }
}
