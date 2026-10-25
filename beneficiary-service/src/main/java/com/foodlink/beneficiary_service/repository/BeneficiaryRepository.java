package com.foodlink.beneficiary_service.repository;

import com.foodlink.beneficiary_service.entity.Beneficiary;
import com.foodlink.beneficiary_service.entity.BeneficiaryCategory;
import com.foodlink.beneficiary_service.entity.EligibilityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    List<Beneficiary> findByIsActiveTrue();

    List<Beneficiary> findByCategory(BeneficiaryCategory category);

    List<Beneficiary> findByEligibilityStatus(EligibilityStatus eligibilityStatus);

    List<Beneficiary> findByLocationIgnoreCase(String location);

    boolean existsByNameIgnoreCaseAndContactNumber(String name, String contactNumber);

    long countByEligibilityStatus(EligibilityStatus eligibilityStatus);
}