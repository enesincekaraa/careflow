package com.careflow.analyticsservice.repository;

import com.careflow.analyticsservice.model.AgeGroupStatistics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgeGroupStatisticsRepository extends JpaRepository<AgeGroupStatistics, String> {
}