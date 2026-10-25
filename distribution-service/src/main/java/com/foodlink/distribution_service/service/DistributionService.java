package com.foodlink.distribution_service.service;

import com.foodlink.distribution_service.entity.Distribution;
import com.foodlink.distribution_service.entity.DistributionStatus;
import com.foodlink.distribution_service.repository.DistributionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class DistributionService {

    @Autowired
    private DistributionRepository distributionRepository;

    private static final Map<DistributionStatus, Set<DistributionStatus>> ALLOWED_TRANSITIONS = Map.of(
            DistributionStatus.PLANNED, Set.of(DistributionStatus.DISPATCHED, DistributionStatus.CANCELLED),
            DistributionStatus.DISPATCHED, Set.of(DistributionStatus.DELIVERED, DistributionStatus.FAILED),
            DistributionStatus.DELIVERED, Set.of(),
            DistributionStatus.CANCELLED, Set.of(),
            DistributionStatus.FAILED, Set.of(DistributionStatus.PLANNED)
    );

    public List<Distribution> getAllDistributions() {
        return distributionRepository.findAll();
    }

    public Optional<Distribution> getDistributionById(Long id) {
        return distributionRepository.findById(id);
    }

    public List<Distribution> getByBeneficiary(Long beneficiaryId) {
        return distributionRepository.findByBeneficiaryId(beneficiaryId);
    }

    public List<Distribution> getByStatus(DistributionStatus status) {
        return distributionRepository.findByStatus(status);
    }

    public List<Distribution> getByFoodItem(Long foodItemId) {
        return distributionRepository.findByFoodItemId(foodItemId);
    }

    public List<Distribution> getByCentre(String centre) {
        return distributionRepository.findByDistributionCentreIgnoreCase(centre);
    }

    public List<Distribution> getByDateRange(LocalDate startDate, LocalDate endDate) {
        return distributionRepository.findByDistributionDateBetween(startDate, endDate);
    }

    public Double getTotalDeliveredForFoodItem(Long foodItemId) {
        return distributionRepository.getTotalDeliveredQuantityForFoodItem(foodItemId);
    }

    public Double getTotalDeliveredForBeneficiary(Long beneficiaryId) {
        return distributionRepository.getTotalDeliveredQuantityForBeneficiary(beneficiaryId);
    }

    public long countByStatus(DistributionStatus status) {
        return distributionRepository.countByStatus(status);
    }

    public Distribution createDistribution(Distribution distribution) {
        if (distribution.getStatus() == null) {
            distribution.setStatus(DistributionStatus.PLANNED);
        }
        if (distribution.getStatus() != DistributionStatus.PLANNED) {
            throw new IllegalArgumentException(
                    "New distributions must start with status PLANNED");
        }
        if (distribution.getPlannedDate() != null
                && distribution.getPlannedDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Planned date cannot be in the past");
        }
        return distributionRepository.save(distribution);
    }

    public Distribution updateDistribution(Long id, Distribution updated) {
        return distributionRepository.findById(id).map(existing -> {
            if (existing.getStatus() == DistributionStatus.DELIVERED
                    || existing.getStatus() == DistributionStatus.CANCELLED) {
                throw new IllegalArgumentException(
                        "Cannot modify a distribution with status " + existing.getStatus());
            }
            existing.setBeneficiaryId(updated.getBeneficiaryId());
            existing.setFoodItemId(updated.getFoodItemId());
            existing.setInventoryId(updated.getInventoryId());
            existing.setQuantity(updated.getQuantity());
            existing.setPlannedDate(updated.getPlannedDate());
            existing.setDistributionCentre(updated.getDistributionCentre());
            existing.setDistributedBy(updated.getDistributedBy());
            existing.setReceivedBy(updated.getReceivedBy());
            existing.setRemarks(updated.getRemarks());
            return distributionRepository.save(existing);
        }).orElse(null);
    }

    public Distribution changeStatus(Long id, DistributionStatus newStatus, String actor) {
        return distributionRepository.findById(id).map(existing -> {
            DistributionStatus currentStatus = existing.getStatus();
            Set<DistributionStatus> allowed = ALLOWED_TRANSITIONS.get(currentStatus);

            if (allowed == null || !allowed.contains(newStatus)) {
                throw new IllegalArgumentException(
                        "Invalid status transition: " + currentStatus + " -> " + newStatus
                                + ". Allowed from " + currentStatus + ": "
                                + (allowed == null || allowed.isEmpty() ? "none (terminal state)" : allowed));
            }

            existing.setStatus(newStatus);

            if (newStatus == DistributionStatus.DISPATCHED && actor != null) {
                existing.setDistributedBy(actor);
            }
            if (newStatus == DistributionStatus.DELIVERED) {
                existing.setDistributionDate(LocalDate.now());
                if (actor != null) {
                    existing.setReceivedBy(actor);
                }
            }

            return distributionRepository.save(existing);
        }).orElse(null);
    }

    public void deleteDistribution(Long id) {
        distributionRepository.deleteById(id);
    }
}