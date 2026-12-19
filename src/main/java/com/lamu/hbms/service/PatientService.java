package com.lamu.hbms.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.lamu.hbms.dto.AdmissionRequestDto;
import com.lamu.hbms.dto.ClinicalUpdateRequestDto;
import com.lamu.hbms.exception.BedUnavailableException;
import com.lamu.hbms.exception.DuplicateAdmissionException;
import com.lamu.hbms.exception.ResourceNotFoundException;
import com.lamu.hbms.model.GenderEnum;
import com.lamu.hbms.model.PatientRecordEnum;
import com.lamu.hbms.model.PatientStatusEnum;
import com.lamu.hbms.model.User;
import com.lamu.hbms.model.Ward;
import com.lamu.hbms.repository.PatientRecordRepo;
import com.lamu.hbms.repository.UserRepo;
import com.lamu.hbms.repository.WardRepo;

import jakarta.transaction.Transactional;

@Service
public class PatientService {
    private final PatientRecordRepo patientRepo;
    private final WardRepo wardRepo;
    private final UserRepo userRepo;

    public PatientService(PatientRecordRepo patientRepo,
        WardRepo wardRepo,UserRepo userRepo){
            this.patientRepo = patientRepo;
            this.wardRepo = wardRepo;
            this.userRepo = userRepo;
        }
    
    //bussiness logic
    @Transactional
    public PatientRecordEnum admitPatient(AdmissionRequestDto req){
        boolean alreadyActive= patientRepo.existsByContactNumberAndStatusIn(
                    req.contactNumber(),
                    List.of(PatientStatusEnum.WAITING,PatientStatusEnum.ADMITTED)
        );
        if(alreadyActive){
            throw new DuplicateAdmissionException(
                "Patient with contact"+req.contactNumber()+"is already WAITING/ADMITTED"
            );
        }
        Ward ward = wardRepo.findById(req.wardId())
                    .orElseThrow(()-> new ResourceNotFoundException("Ward not found with ID: "+ req.wardId()));
        if(ward.getVacantBeds()<=0){
            throw new BedUnavailableException("No vacant beds available in ward:"+ward.getName());
        }

        User doctor = userRepo.findById(req.doctorId())
                            .orElseThrow(()-> new ResourceNotFoundException("Doctor not found with ID: "+req.doctorId())
                        );
            ward.setVacantBeds(ward.getVacantBeds() - 1);
        wardRepo.save(ward);

        PatientRecordEnum record = mapToNewAdmission(req, ward, doctor);

        return patientRepo.save(record);
    }
    public List<PatientRecordEnum> getDoctorQueue(String doctorLoginId){
        User doctor = userRepo.findByLoginId(doctorLoginId)
                                .orElseThrow(()->new ResourceNotFoundException("Doctor not found with login ID:" + doctorLoginId));
        return patientRepo.findByAssignedDoctorAndStatus(doctor,PatientStatusEnum.ADMITTED);
    }
    @Transactional
    public PatientRecordEnum updateClinicalNotes(Long patientId,ClinicalUpdateRequestDto req){
        PatientRecordEnum patient = patientRepo.findById(patientId)
                                        .orElseThrow(()->new ResourceNotFoundException("Patient not found with id= "+patientId));
    
        patient.setDiagnosis(req.diagnosis());
        patient.setTreatment(req.treatment());
        patient.setPrescription(req.prescription());
                                        
        return patientRepo.save(patient);
    }
    @Transactional
    public PatientRecordEnum dischargePatient(Long patientId){
        PatientRecordEnum patient = patientRepo.findById(patientId)
                                                .orElseThrow(()->new ResourceNotFoundException("Patient not found with ID:"+patientId));
        if(patient.getStatus()==PatientStatusEnum.DISCHARGED){
            return patient;
        }
        patient.setStatus(PatientStatusEnum.DISCHARGED);
        patient.setDischargedAt(LocalDateTime.now());   
        
        Ward ward = patient.getWard();
        if(ward != null && ward.getVacantBeds()<ward.getTotalBeds()){
            ward.setVacantBeds(ward.getVacantBeds()+1);
            wardRepo.save(ward);
        }
        return patientRepo.save(patient);
    }
     @Transactional
    public void importCsv(MultipartFile file) {
        Map<String, Ward> wardsByName = loadWardsByName();
        List<PatientRecordEnum> recordsToSave = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] cols = line.split(",");
                if (line.isBlank() || cols.length < 3) {
                    continue;
                }

                String patientName = cols[0].trim();
                String roomType = cols[1].trim();
                String action = cols[2].trim().toUpperCase();

                Ward ward = wardsByName.get(roomType.toLowerCase());
                if (ward == null) {
                    throw new ResourceNotFoundException("Ward not found in CSV: " + roomType);
                }

                                if ("ADMIT".equals(action)) {
                    if (ward.getVacantBeds() <= 0) {
                        throw new BedUnavailableException("No vacant beds in ward: " + ward.getName());
                    }
                    ward.setVacantBeds(ward.getVacantBeds() - 1);

                    PatientRecordEnum record = new PatientRecordEnum();
                    record.setFullName(patientName);
                    record.setAge(0);
                    record.setGender(GenderEnum.OTHER);
                    record.setContactNumber("N/A");
                    record.setReasonForVisit("CSV Batch Import");
                    record.setWard(ward);
                    record.setStatus(PatientStatusEnum.ADMITTED);
                    record.setAdmittedAt(LocalDateTime.now());
                    recordsToSave.add(record);
                } else if ("DISCHARGE".equals(action) && ward.getVacantBeds() < ward.getTotalBeds()) {
                    ward.setVacantBeds(ward.getVacantBeds() + 1);
                }

            }

            wardRepo.saveAll(wardsByName.values());
            patientRepo.saveAll(recordsToSave);
        } catch (IOException ex) {
            throw new IllegalArgumentException("Failed to read CSV file: " + ex.getMessage(), ex);
        }
    }


    private PatientRecordEnum mapToNewAdmission(AdmissionRequestDto req, Ward ward, User doctor) {
        PatientRecordEnum record = new PatientRecordEnum();
        record.setFullName(req.fullName());
        record.setAdmittedAt(LocalDateTime.now());
        record.setAge(req.age());
        record.setGender(req.gender());
        record.setContactNumber(req.contactNumber());
        record.setAddress(req.address());
        record.setReasonForVisit(req.reasonForVisit());
        record.setWard(ward);
        record.setAssignedDoctor(doctor);
        record.setStatus(PatientStatusEnum.ADMITTED);
        return record;
    }
     private Map<String, Ward> loadWardsByName() {
        Map<String, Ward> map = new HashMap<>();
        for (Ward ward : wardRepo.findAll()) {
            map.put(ward.getName().trim().toLowerCase(), ward);
        }
        return map;
    }
}