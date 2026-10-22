package com.foodlink.beneficiary_service.service;

import com.foodlink.beneficiary_service.repository.BeneficiaryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.foodlink.beneficiary_service.entity.Beneficiary;

import java.util.List;
import java.util.Optional;

@Service
public class BeneficiaryService {

    @Autowired
    private BeneficiaryRepository beneficiaryRepository;

    public List<Beneficiary> getAllBeneficiaries(){
        return beneficiaryRepository.findAll();
    }

    public Optional<Beneficiary> getBeneficiaryById(Long id){
        return beneficiaryRepository.findById(id);
    }

    public Beneficiary createBeneficiary(Beneficiary beneficiary){
        return beneficiaryRepository.save(beneficiary);
    }

    public Beneficiary updateBeneficiary(Long id, Beneficiary updateBeneficiary) {
        return beneficiaryRepository.findById(id).map(existing->{
            existing.setName(updateBeneficiary.getName());
            existing.setAge(updateBeneficiary.getAge());
            existing.setGender(updateBeneficiary.getGender());
            existing.setContactNumber(updateBeneficiary.getContactNumber());
            existing.setLocation(updateBeneficiary.getLocation());
            existing.setFamilySize(updateBeneficiary.getFamilySize());
            existing.setIncomeGroup(updateBeneficiary.getIncomeGroup());
            existing.setCategory(updateBeneficiary.getCategory());
            existing.setNutritionalRequirement(updateBeneficiary.getNutritionalRequirement());
            existing.setIsEligible(updateBeneficiary.getIsEligible());
            return beneficiaryRepository.save(existing);
        }).orElse(null);
    }

    public void deleteBeneficiary(Long id){
        beneficiaryRepository.deleteById(id);
    }
}
