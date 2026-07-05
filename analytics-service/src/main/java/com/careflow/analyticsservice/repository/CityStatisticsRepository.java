package com.careflow.analyticsservice.repository;

import com.careflow.analyticsservice.model.CityStatistics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CityStatisticsRepository extends JpaRepository<CityStatistics, String> {
}