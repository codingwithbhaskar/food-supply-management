package com.foodlink.distribution_service.service;

import com.foodlink.distribution_service.entity.Distribution;
import com.foodlink.distribution_service.repository.DistributionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DistributionService {

    @Autowired
    private DistributionRepository distributionRepository;

    public List<Distribution> getAllDistributions() {
        return distributionRepository.findAll();
    }

    public Optional<Distribution> getDistributionById(Long id) {
        return distributionRepository.findById(id);
    }

    public Distribution createDistribution(Distribution distribution) {
        return distributionRepository.save(distribution);
    }

    public Distribution updateDistribution(Long id, Distribution updatedDistribution) {
        return distributionRepository.findById(id).map(existing -> {
            existing.setBeneficiaryId(updatedDistribution.getBeneficiaryId());
            existing.setDistributionDate(updatedDistribution.getDistributionDate());
            existing.setStatus(updatedDistribution.getStatus());
            existing.setFoodItemId(updatedDistribution.getFoodItemId());
            existing.setQuantity(updatedDistribution.getQuantity());
            return distributionRepository.save(existing);
        }).orElse(null);
    }

    public void deleteDistribution(Long id) {
        distributionRepository.deleteById(id);
    }
}