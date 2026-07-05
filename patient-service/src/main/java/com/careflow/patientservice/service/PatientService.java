package com.careflow.patientservice.service;

import com.careflow.patientservice.dto.PatientRequestDTO;
import com.careflow.patientservice.event.PatientCreatedEvent;
import com.careflow.patientservice.exception.BillingServiceException;
import com.careflow.patientservice.exception.EmailAlreadyExistsException;
import com.careflow.patientservice.exception.PatientNotFoundException;
import com.careflow.patientservice.grpc.BillingServiceGrpcClient;
import com.careflow.patientservice.kafka.PatientEventProducer;
import com.careflow.patientservice.mapper.PatientMapper;
import com.careflow.patientservice.model.Patient;
import com.careflow.patientservice.model.PatientResponseDTO;
import com.careflow.patientservice.repository.PatientRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PatientService {

    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final PatientEventProducer patientEventProducer;

    public PatientService(PatientRepository patientRepository, BillingServiceGrpcClient billingServiceGrpcClient, PatientEventProducer patientEventProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.patientEventProducer = patientEventProducer;
    }

    public List<PatientResponseDTO> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(PatientMapper::toResponseDTO)
                .toList();
    }

    public PatientResponseDTO createPatient(PatientRequestDTO req) {
        if (patientRepository.existsByEmail(req.email())) {
            throw new EmailAlreadyExistsException("A patient with this email already exists: " + req.email());
        }
        Patient patient = Patient.create(
                req.name(),
                req.email(),
                req.address(),
                req.dateOfBirth()
        );

        Patient saved = patientRepository.save(patient);
       try {
           billingServiceGrpcClient.createBillingAccount(
                   saved.getId(),
                   saved.getName(),
                   saved.getEmail()
           );
       }catch (Exception e){
           patientRepository.delete(saved);
           throw new BillingServiceException(
                   "Failed to create billing account, patient creation rolled back: " + e.getMessage()
           );
       }

       try {
           patientEventProducer.publishPatientCreated(new PatientCreatedEvent(
               saved.getId(),
               saved.getName(),
               saved.getEmail(),
               saved.getAddress(),
               saved.getDateOfBirth()
       ));


       }catch (Exception e){
           log.error("Failed to publish PatientCreatedEvent for patient {}: {}",
                     saved.getId(), e.getMessage());

       }


        return PatientMapper.toResponseDTO(saved);
    }


    public PatientResponseDTO updatePatient(String id, PatientRequestDTO requestDTO) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found: " + id));

        if (patientRepository.existsByEmailAndIdNot(requestDTO.email(), id)) {
            throw new EmailAlreadyExistsException(
                    "A patient with this email already exists: " + requestDTO.email());
        }

        patient.updateDetails(
                requestDTO.name(),
                requestDTO.email(),
                requestDTO.address(),
                requestDTO.dateOfBirth()
        );

        Patient updatedPatient = patientRepository.save(patient);
        return PatientMapper.toResponseDTO(updatedPatient);
    }



    public void deletePatient(String id) {
        if (!patientRepository.existsById(id)) {
            throw new PatientNotFoundException("Patient not found: " + id);
        }
        patientRepository.deleteById(id);
    }




}
