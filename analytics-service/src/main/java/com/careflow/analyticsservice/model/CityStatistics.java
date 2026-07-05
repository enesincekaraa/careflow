package com.careflow.analyticsservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "city_statistics")
@Getter
public class CityStatistics {

    @Id
    @Column(name = "city")
    private String city;

    @Column(name = "patient_count", nullable = false)
    private long patientCount;

    protected CityStatistics() {
    }

    private CityStatistics(String city, long patientCount) {
        this.city = city;
        this.patientCount = patientCount;
    }

    public static CityStatistics createNew(String city) {
        return new CityStatistics(city, 1L);
    }

    public void increment() {
        this.patientCount++;
    }
}
