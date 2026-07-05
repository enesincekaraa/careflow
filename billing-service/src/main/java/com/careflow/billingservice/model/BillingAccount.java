package com.careflow.billingservice.model;


import io.hypersistence.tsid.TSID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "billing_accounts")
@Getter
public class BillingAccount {

    @Id
    private String id;

    @Column(name = "patient_id", nullable = false,unique = true)
    private String patientId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected BillingAccount() {}

    private BillingAccount(String id, String patientId, String name, String email, String status, LocalDateTime createdAt) {
        this.id = id;
        this.patientId = patientId;
        this.name = name;
        this.email = email;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static BillingAccount create(String patientId, String name, String email) {
        return new BillingAccount(
                TSID.fast().toString(),
                patientId,
                name,
                email,
                "ACTIVE",
                LocalDateTime.now()
        );
    }
}
