package com.foodlink.distribution_service.service;

import com.foodlink.distribution_service.entity.Distribution;
import com.foodlink.distribution_service.entity.DistributionStatus;
import com.foodlink.distribution_service.client.InventoryStockClient;
import com.foodlink.distribution_service.repository.DistributionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class DistributionService {

    private static final Logger log = LoggerFactory.getLogger(DistributionService.class);

    @Autowired
    private DistributionRepository distributionRepository;

    @Autowired
    private InventoryStockClient inventoryStockClient;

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
            // Fields the status machine owns were dropped in silence here.
            rejectChange("status", updated.getStatus(), existing.getStatus());
            rejectChange("distributionDate", updated.getDistributionDate(), existing.getDistributionDate());

            // createDistribution refuses a planned date in the past; this path did
            // not, so an update could backdate a distribution past that rule.
            // Keeping an already-past date is allowed, only moving it is not.
            if (updated.getPlannedDate() != null
                    && !updated.getPlannedDate().equals(existing.getPlannedDate())
                    && updated.getPlannedDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Planned date cannot be in the past");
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

            // Stock moves when goods physically move, which is at dispatch, not
            // at delivery. Until now nothing ever left inventory, so stock figures
            // drifted from reality as soon as the system was used.
            //
            // DISPATCHED takes stock out, FAILED puts it back. Those are the only
            // two transitions that touch stock, and they balance: the
            // FAILED -> PLANNED -> DISPATCHED path the state machine allows deducts
            // again, which is correct, because the goods leave again. DELIVERED
            // needs no movement; the stock already left at dispatch.
            boolean issued = false;
            boolean returned = false;

            if (newStatus == DistributionStatus.DISPATCHED) {
                if (existing.getInventoryId() == null) {
                    throw new IllegalArgumentException(
                            "Cannot dispatch distribution " + id + " without an inventoryId:"
                                    + " the batch the stock comes from must be set first");
                }
                // Deliberately before the save. If inventory refuses -- not enough
                // stock, or the batch is quarantined or expired -- this throws and
                // the status never changes, so the two can never disagree.
                inventoryStockClient.issueStock(existing.getInventoryId(), existing.getQuantity());
                issued = true;
            } else if (newStatus == DistributionStatus.FAILED && existing.getInventoryId() != null) {
                inventoryStockClient.returnStock(existing.getInventoryId(), existing.getQuantity());
                returned = true;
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

            try {
                return distributionRepository.save(existing);
            } catch (RuntimeException ex) {
                // The stock movement is already committed in another service and no
                // local transaction can roll it back, so undo it explicitly. This is
                // a compensating action, not a rollback: if it also fails the two
                // services are out of step and only the log will say so.
                if (issued) {
                    compensate(() -> inventoryStockClient.returnStock(
                            existing.getInventoryId(), existing.getQuantity()), id);
                } else if (returned) {
                    compensate(() -> inventoryStockClient.issueStock(
                            existing.getInventoryId(), existing.getQuantity()), id);
                }
                throw ex;
            }
        }).orElse(null);
    }

    /**
     * Fields this update does not apply are rejected rather than silently
     * discarded. A client that sends the record back unchanged (the usual
     * GET-then-PUT round trip) passes, because only an attempted change
     * fails. Previously such a field was dropped without a word and the
     * caller got 200 with the old value still stored.
     */
    private static void rejectChange(String field, Object incoming, Object current) {
        if (incoming != null && !incoming.equals(current)) {
            String hint = "status".equals(field)
                    ? " Use PATCH /api/distributions/{id}/status/{newStatus} to change it."
                    : "";
            throw new IllegalArgumentException(
                    "Field '" + field + "' cannot be changed through this update"
                            + " (current value: " + current + ")." + hint);
        }
    }

    public void deleteDistribution(Long id) {
        // A dispatched distribution has stock standing against it. Deleting the
        // record would strand that stock outside the warehouse with nothing left
        // to explain it, so the dispatch has to be resolved first.
        distributionRepository.findById(id).ifPresent(existing -> {
            if (existing.getStatus() == DistributionStatus.DISPATCHED) {
                throw new IllegalArgumentException(
                        "Cannot delete distribution " + id + " while it is DISPATCHED:"
                                + " its stock has already left inventory. Mark it DELIVERED"
                                + " or FAILED first.");
            }
        });
        distributionRepository.deleteById(id);
    }

    private void compensate(Runnable reversal, Long distributionId) {
        try {
            reversal.run();
            log.warn("Reversed the stock movement for distribution {} after the save failed",
                    distributionId);
        } catch (RuntimeException reversalFailure) {
            log.error("Could not reverse the stock movement for distribution {}."
                    + " Inventory and this distribution are now inconsistent and need"
                    + " manual correction.", distributionId, reversalFailure);
        }
    }
}