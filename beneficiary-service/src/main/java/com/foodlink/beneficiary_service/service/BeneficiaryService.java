package com.foodlink.beneficiary_service.service;

import com.foodlink.beneficiary_service.entity.Beneficiary;
import com.foodlink.beneficiary_service.entity.BeneficiaryCategory;
import com.foodlink.beneficiary_service.entity.EligibilityStatus;
import com.foodlink.beneficiary_service.exception.DuplicateResourceException;
import com.foodlink.beneficiary_service.repository.BeneficiaryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BeneficiaryService {

    @Autowired
    private BeneficiaryRepository beneficiaryRepository;

    public List<Beneficiary> getAllBeneficiaries() {
        return beneficiaryRepository.findAll();
    }

    public List<Beneficiary> getActiveBeneficiaries() {
        return beneficiaryRepository.findByIsActiveTrue();
    }

    public List<Beneficiary> getBeneficiariesByCategory(BeneficiaryCategory category) {
        return beneficiaryRepository.findByCategory(category);
    }

    public List<Beneficiary> getBeneficiariesByEligibility(EligibilityStatus status) {
        return beneficiaryRepository.findByEligibilityStatus(status);
    }

    public List<Beneficiary> getBeneficiariesByLocation(String location) {
        return beneficiaryRepository.findByLocationIgnoreCase(location);
    }

    public long countByEligibility(EligibilityStatus status) {
        return beneficiaryRepository.countByEligibilityStatus(status);
    }

    public Optional<Beneficiary> getBeneficiaryById(Long id) {
        return beneficiaryRepository.findById(id);
    }

    public Beneficiary createBeneficiary(Beneficiary beneficiary) {
        if (beneficiary.getContactNumber() != null &&
                beneficiaryRepository.existsByNameIgnoreCaseAndContactNumber(
                        beneficiary.getName(), beneficiary.getContactNumber())) {
            throw new DuplicateResourceException(
                    "Beneficiary already registered with this name and contact number");
        }

        if (beneficiary.getRegistrationDate() == null) {
            beneficiary.setRegistrationDate(LocalDate.now());
        }
        if (beneficiary.getEligibilityStatus() == null) {
            beneficiary.setEligibilityStatus(EligibilityStatus.PENDING_VERIFICATION);
        }
        if (beneficiary.getIsActive() == null) {
            beneficiary.setIsActive(true);
        }
        if (beneficiary.getDailyCalorieRequirement() == null) {
            beneficiary.setDailyCalorieRequirement(
                    calculateDefaultCalorieRequirement(beneficiary.getCategory()));
        }

        return beneficiaryRepository.save(beneficiary);
    }

    public Beneficiary updateBeneficiary(Long id, Beneficiary updated) {
        return beneficiaryRepository.findById(id).map(existing -> {
            // createBeneficiary rejects a repeated name + contact number, but this
            // path did not, so the same person could be duplicated through an update.
            // There is no UNIQUE constraint behind it, so the duplicate was stored.
            if (updated.getContactNumber() != null
                    && beneficiaryRepository.existsByNameIgnoreCaseAndContactNumberAndIdNot(
                            updated.getName(), updated.getContactNumber(), id)) {
                throw new DuplicateResourceException(
                        "Beneficiary already registered with this name and contact number");
            }
            existing.setName(updated.getName());
            existing.setAge(updated.getAge());
            existing.setGender(updated.getGender());
            existing.setContactNumber(updated.getContactNumber());
            existing.setAddress(updated.getAddress());
            existing.setLocation(updated.getLocation());
            existing.setFamilySize(updated.getFamilySize());
            existing.setIncomeGroup(updated.getIncomeGroup());
            existing.setCategory(updated.getCategory());
            existing.setDailyCalorieRequirement(updated.getDailyCalorieRequirement());
            existing.setDietaryRestrictions(updated.getDietaryRestrictions());
            if (updated.getEligibilityStatus() != null) {
                existing.setEligibilityStatus(updated.getEligibilityStatus());
            }
            if (updated.getIsActive() != null) {
                existing.setIsActive(updated.getIsActive());
            }
            return beneficiaryRepository.save(existing);
        }).orElse(null);
    }

    public Beneficiary updateEligibilityStatus(Long id, EligibilityStatus status) {
        return beneficiaryRepository.findById(id).map(existing -> {
            existing.setEligibilityStatus(status);
            return beneficiaryRepository.save(existing);
        }).orElse(null);
    }

    public Beneficiary deactivateBeneficiary(Long id) {
        return beneficiaryRepository.findById(id).map(existing -> {
            existing.setIsActive(false);
            return beneficiaryRepository.save(existing);
        }).orElse(null);
    }

    public void deleteBeneficiary(Long id) {
        beneficiaryRepository.deleteById(id);
    }

    private Double calculateDefaultCalorieRequirement(BeneficiaryCategory category) {
        if (category == null) {
            return 2000.0;
        }
        return switch (category) {
            case CHILD -> 1400.0;
            case PREGNANT_WOMAN -> 2500.0;
            case LACTATING_MOTHER -> 2700.0;
            case ELDERLY -> 1800.0;
            case DISABLED -> 2100.0;
            case GENERAL -> 2000.0;
        };
    }
}