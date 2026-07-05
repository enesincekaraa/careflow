package com.careflow.analyticsservice.service;

import org.springframework.stereotype.Service;
import com.careflow.analyticsservice.event.PatientCreatedEvent;
import com.careflow.analyticsservice.model.AgeGroupStatistics;
import com.careflow.analyticsservice.model.CityStatistics;
import com.careflow.analyticsservice.model.DailyRegistrationStatistics;
import com.careflow.analyticsservice.model.PatientEvent;
import com.careflow.analyticsservice.repository.AgeGroupStatisticsRepository;
import com.careflow.analyticsservice.repository.CityStatisticsRepository;
import com.careflow.analyticsservice.repository.DailyRegistrationStatisticsRepository;
import com.careflow.analyticsservice.repository.PatientEventRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

@Service
public class AnalyticsService {

    private final PatientEventRepository patientEventRepository;
    private final CityStatisticsRepository cityStatisticsRepository;
    private final AgeGroupStatisticsRepository ageGroupStatisticsRepository;
    private final DailyRegistrationStatisticsRepository dailyRegistrationStatisticsRepository;

    public AnalyticsService(PatientEventRepository patientEventRepository,
                            CityStatisticsRepository cityStatisticsRepository,
                            AgeGroupStatisticsRepository ageGroupStatisticsRepository,
                            DailyRegistrationStatisticsRepository dailyRegistrationStatisticsRepository) {
        this.patientEventRepository = patientEventRepository;
        this.cityStatisticsRepository = cityStatisticsRepository;
        this.ageGroupStatisticsRepository = ageGroupStatisticsRepository;
        this.dailyRegistrationStatisticsRepository = dailyRegistrationStatisticsRepository;
    }

    @Transactional
    public void processPatientCreatedEvent(PatientCreatedEvent event) {
        PatientEvent patientEvent = PatientEvent.create(
                event.patientId(),
                event.name(),
                event.email(),
                event.address(),
                event.dateOfBirth()
        );

        patientEventRepository.save(patientEvent);


        String city = extractCity(event.address());

        CityStatistics cityStats = cityStatisticsRepository.findById(city).
                map(existing->{
                    existing.increment();
                    return existing;
                })
                .orElseGet(()->CityStatistics.createNew(city));

        cityStatisticsRepository.save(cityStats);


        String ageGroup = calculateAgeGroup(event.dateOfBirth());
        AgeGroupStatistics ageGroupStats = ageGroupStatisticsRepository.findById(ageGroup)
                .map(existing -> {
                    existing.increment();
                    return existing;
                })
                .orElseGet(() -> AgeGroupStatistics.createNew(ageGroup));

        ageGroupStatisticsRepository.save(ageGroupStats);

        LocalDate today = LocalDate.now();
        DailyRegistrationStatistics dailyStats = dailyRegistrationStatisticsRepository.findById(today)
                .map(existing -> {
                    existing.increment();
                    return existing;
                })
                .orElseGet(() -> DailyRegistrationStatistics.createNew(today));
        dailyRegistrationStatisticsRepository.save(dailyStats);
    }

    private String extractCity(String address) {
        String[] parts = address.split(",");
        return parts[0].trim();
    }


    public static final NavigableMap<Integer,String> AGE_GROUPS = new TreeMap<>(
            Map.of(
                    0, "0-18",
                    19, "19-35",
                    36, "36-60",
                    61, "60+"
            )
    );
    private String calculateAgeGroup(LocalDate dateOfBirth) {
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        return AGE_GROUPS.floorEntry(age).getValue();
    }




}
