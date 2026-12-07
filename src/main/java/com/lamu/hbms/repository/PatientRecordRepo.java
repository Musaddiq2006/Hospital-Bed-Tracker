package com.lamu.hbms.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lamu.hbms.model.PatientRecord;
import com.lamu.hbms.model.PatientStatus;
import com.lamu.hbms.model.User;

public interface PatientRecordRepo extends JpaRepository<PatientRecord,Long>{
    boolean existsByContactNumberAndStatusIn(String contactNumber, Collection<PatientStatus> statuses);
    List<PatientRecord> findByAssignedDoctorAndStatus(User assignedDoctor, PatientStatus status);
}
