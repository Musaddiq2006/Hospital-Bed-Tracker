package com.lamu.hbms.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lamu.hbms.model.PatientRecordEnum;
import com.lamu.hbms.model.PatientStatusEnum;
import com.lamu.hbms.model.User;

public interface PatientRecordRepo extends JpaRepository<PatientRecordEnum,Long>{
    boolean existsByContactNumberAndStatusIn(String contactNumber, Collection<PatientStatusEnum> statuses);
    List<PatientRecordEnum> findByAssignedDoctorAndStatus(User assignedDoctor, PatientStatusEnum status);
}
