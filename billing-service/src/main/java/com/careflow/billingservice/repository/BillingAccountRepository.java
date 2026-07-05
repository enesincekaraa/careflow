package com.careflow.billingservice.repository;

import com.careflow.billingservice.model.BillingAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingAccountRepository extends JpaRepository<BillingAccount,String> {
    boolean existsByPatientId(String patientId);
}
