package com.careflow.analyticsservice.repository;

import com.careflow.analyticsservice.model.DailyRegistrationStatistics;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface DailyRegistrationStatisticsRepository extends JpaRepository<DailyRegistrationStatistics, LocalDate> {
}
