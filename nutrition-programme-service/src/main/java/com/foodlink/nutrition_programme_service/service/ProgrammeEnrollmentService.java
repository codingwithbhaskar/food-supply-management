package com.foodlink.nutrition_programme_service.service;

import com.foodlink.nutrition_programme_service.entity.ProgrammeEnrollment;
import com.foodlink.nutrition_programme_service.repository.ProgrammeEnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProgrammeEnrollmentService {

    @Autowired
    private ProgrammeEnrollmentRepository programmeEnrollmentRepository;

    public List<ProgrammeEnrollment> getAllEnrollments() {
        return programmeEnrollmentRepository.findAll();
    }

    public Optional<ProgrammeEnrollment> getEnrollmentById(Long id) {
        return programmeEnrollmentRepository.findById(id);
    }

    public ProgrammeEnrollment createEnrollment(ProgrammeEnrollment enrollment) {
        return programmeEnrollmentRepository.save(enrollment);
    }

    public ProgrammeEnrollment updateEnrollment(Long id, ProgrammeEnrollment updatedEnrollment) {
        return programmeEnrollmentRepository.findById(id).map(existing -> {
            existing.setProgrammeId(updatedEnrollment.getProgrammeId());
            existing.setBeneficiaryId(updatedEnrollment.getBeneficiaryId());
            existing.setEnrollmentDate(updatedEnrollment.getEnrollmentDate());
            existing.setStatus(updatedEnrollment.getStatus());
            existing.setNotes(updatedEnrollment.getNotes());
            return programmeEnrollmentRepository.save(existing);
        }).orElse(null);
    }

    public void deleteEnrollment(Long id) {
        programmeEnrollmentRepository.deleteById(id);
    }
}