package com.careflow.analyticsservice.model;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Entity
@Table(name = "daily_registration_statistics")
@Getter
public class DailyRegistrationStatistics {

    @Id
    @Column(name = "registration_date")
    private LocalDate registrationDate;

    @Column(name = "patient_count", nullable = false)
    private long patientCount;

    protected DailyRegistrationStatistics() {
    }

    private DailyRegistrationStatistics(LocalDate registrationDate, long patientCount) {
        this.registrationDate = registrationDate;
        this.patientCount = patientCount;
    }

    public static DailyRegistrationStatistics createNew(LocalDate registrationDate) {
        return new DailyRegistrationStatistics(registrationDate, 1L);
    }

    public void increment() {
        this.patientCount++;
    }
}