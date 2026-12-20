package com.lamu.hbms.controller;

import com.lamu.hbms.dto.AdmissionRequestDto;
import com.lamu.hbms.dto.ClinicalUpdateRequestDto;
import com.lamu.hbms.model.PatientRecordEnum;
import com.lamu.hbms.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping("/admit")
    public ResponseEntity<PatientRecordEnum> admitPatient(@Valid @RequestBody AdmissionRequestDto req) {
        PatientRecordEnum saved = patientService.admitPatient(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/doctor/{loginId}/queue")
    public ResponseEntity<List<PatientRecordEnum>> getDoctorQueue(@PathVariable String loginId) {
        return ResponseEntity.ok(patientService.getDoctorQueue(loginId));
    }

    @PutMapping("/{patientId}/clinical")
    public ResponseEntity<PatientRecordEnum> updateClinicalNotes(
            @PathVariable Long patientId,
            @Valid @RequestBody ClinicalUpdateRequestDto req
    ) {
        return ResponseEntity.ok(patientService.updateClinicalNotes(patientId, req));
    }

    @PostMapping("/{patientId}/discharge")
    public ResponseEntity<PatientRecordEnum> dischargePatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(patientService.dischargePatient(patientId));
    }
}
