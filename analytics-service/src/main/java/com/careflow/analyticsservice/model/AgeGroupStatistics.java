package com.careflow.analyticsservice.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "age_group_statistics")
@Getter
public class AgeGroupStatistics {

    @Id
    @Column(name = "age_group")
    private String ageGroup;

    @Column(name = "patient_count", nullable = false)
    private long patientCount;

    protected AgeGroupStatistics() {
    }

    private AgeGroupStatistics(String ageGroup, long patientCount) {
        this.ageGroup = ageGroup;
        this.patientCount = patientCount;
    }

    public static AgeGroupStatistics createNew(String ageGroup) {
        return new AgeGroupStatistics(ageGroup, 1L);
    }

    public void increment() {
        this.patientCount++;
    }
}
