package com.careflow.patientservice.kafka;

import com.careflow.patientservice.event.PatientCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PatientEventProducer {

    private static final String TOPIC = "patient-events";

    private final KafkaTemplate<String, PatientCreatedEvent> kafkaTemplate;

    public PatientEventProducer(KafkaTemplate<String, PatientCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPatientCreated(PatientCreatedEvent event) {
        kafkaTemplate.send(TOPIC,event.patientId(), event);
    }



}
