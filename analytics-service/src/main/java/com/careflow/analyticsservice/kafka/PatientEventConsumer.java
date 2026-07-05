package com.careflow.analyticsservice.kafka;

import com.careflow.analyticsservice.event.PatientCreatedEvent;
import com.careflow.analyticsservice.service.AnalyticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PatientEventConsumer {
    private final AnalyticsService analyticsService;
    public PatientEventConsumer(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }
    @KafkaListener(topics = "patient-events", groupId = "${spring.kafka.consumer.group-id}")
    public void consumePatientCreatedEvent(PatientCreatedEvent event) {
        log.info("Received PatientCreatedEvent for patient: {}", event.patientId());
        analyticsService.processPatientCreatedEvent(event);
    }
}
