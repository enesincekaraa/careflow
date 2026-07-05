package com.careflow.analyticsservice.repository;

import com.careflow.analyticsservice.model.PatientEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientEventRepository extends JpaRepository<PatientEvent, String> {

}