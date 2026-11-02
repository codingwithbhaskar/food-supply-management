package com.foodlink.procurement_service.service;

import com.foodlink.procurement_service.entity.Procurement;
import com.foodlink.procurement_service.entity.ProcurementStatus;
import com.foodlink.procurement_service.repository.ProcurementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class ProcurementService {

    @Autowired
    private ProcurementRepository procurementRepository;

    private static final Map<ProcurementStatus, Set<ProcurementStatus>> ALLOWED_TRANSITIONS = Map.of(
            ProcurementStatus.REQUESTED, Set.of(ProcurementStatus.APPROVED, ProcurementStatus.CANCELLED),
            ProcurementStatus.APPROVED, Set.of(ProcurementStatus.ORDERED, ProcurementStatus.CANCELLED),
            ProcurementStatus.ORDERED, Set.of(ProcurementStatus.DELIVERED, ProcurementStatus.CANCELLED),
            ProcurementStatus.DELIVERED, Set.of(),
            ProcurementStatus.CANCELLED, Set.of()
    );

    public List<Procurement> getAllProcurements() {
        return procurementRepository.findAll();
    }

    public Optional<Procurement> getProcurementById(Long id) {
        return procurementRepository.findById(id);
    }

    public List<Procurement> getByStatus(ProcurementStatus status) {
        return procurementRepository.findByStatus(status);
    }

    public List<Procurement> getByFoodItem(Long foodItemId) {
        return procurementRepository.findByFoodItemId(foodItemId);
    }

    public List<Procurement> getBySupplier(String supplierName) {
        return procurementRepository.findBySupplierNameIgnoreCase(supplierName);
    }

    public List<Procurement> getByDateRange(LocalDate startDate, LocalDate endDate) {
        return procurementRepository.findByOrderDateBetween(startDate, endDate);
    }

    public List<Procurement> getOverdueOrders() {
        return procurementRepository.findOverdueOrders(LocalDate.now());
    }

    /** Money actually spent: delivered orders only. */
    public Double getDeliveredProcurementCost() {
        return procurementRepository.getDeliveredProcurementCost();
    }

    /** Money committed: every order that has not been cancelled. */
    public Double getCommittedProcurementCost() {
        return procurementRepository.getCommittedProcurementCost();
    }

    public long countByStatus(ProcurementStatus status) {
        return procurementRepository.countByStatus(status);
    }

    public Procurement createProcurement(Procurement procurement) {
        if (procurement.getStatus() == null) {
            procurement.setStatus(ProcurementStatus.REQUESTED);
        }
        if (procurement.getStatus() != ProcurementStatus.REQUESTED) {
            throw new IllegalArgumentException("New procurements must start with status REQUESTED");
        }
        if (procurement.getOrderDate() == null) {
            procurement.setOrderDate(LocalDate.now());
        }
        if (procurement.getExpectedDeliveryDate() != null
                && procurement.getExpectedDeliveryDate().isBefore(procurement.getOrderDate())) {
            throw new IllegalArgumentException("Expected delivery date cannot be before the order date");
        }
        procurement.setTotalCost(procurement.getQuantity() * procurement.getUnitPrice());
        return procurementRepository.save(procurement);
    }

    public Procurement updateProcurement(Long id, Procurement updated) {
        return procurementRepository.findById(id).map(existing -> {
            if (existing.getStatus() == ProcurementStatus.DELIVERED
                    || existing.getStatus() == ProcurementStatus.CANCELLED) {
                throw new IllegalArgumentException(
                        "Cannot modify a procurement with status " + existing.getStatus());
            }
            // Fields the status machine and the order record own were dropped
            // in silence here.
            rejectChange("status", updated.getStatus(), existing.getStatus());
            rejectChange("orderDate", updated.getOrderDate(), existing.getOrderDate());
            rejectChange("actualDeliveryDate", updated.getActualDeliveryDate(), existing.getActualDeliveryDate());

            // createProcurement refuses a delivery date before the order date;
            // this path did not, so an update could store that contradiction.
            if (updated.getExpectedDeliveryDate() != null
                    && existing.getOrderDate() != null
                    && updated.getExpectedDeliveryDate().isBefore(existing.getOrderDate())) {
                throw new IllegalArgumentException("Expected delivery date cannot be before the order date");
            }

            existing.setFoodItemId(updated.getFoodItemId());
            existing.setSupplierName(updated.getSupplierName());
            existing.setSupplierContact(updated.getSupplierContact());
            existing.setQuantity(updated.getQuantity());
            existing.setUnitPrice(updated.getUnitPrice());
            existing.setTotalCost(updated.getQuantity() * updated.getUnitPrice());
            existing.setExpectedDeliveryDate(updated.getExpectedDeliveryDate());
            existing.setApprovedBy(updated.getApprovedBy());
            existing.setNotes(updated.getNotes());
            return procurementRepository.save(existing);
        }).orElse(null);
    }

    public Procurement changeStatus(Long id, ProcurementStatus newStatus, String actor) {
        return procurementRepository.findById(id).map(existing -> {
            ProcurementStatus currentStatus = existing.getStatus();
            Set<ProcurementStatus> allowed = ALLOWED_TRANSITIONS.get(currentStatus);

            if (allowed == null || !allowed.contains(newStatus)) {
                throw new IllegalArgumentException(
                        "Invalid status transition: " + currentStatus + " -> " + newStatus
                                + ". Allowed from " + currentStatus + ": "
                                + (allowed == null || allowed.isEmpty() ? "none (terminal state)" : allowed));
            }

            existing.setStatus(newStatus);

            if (newStatus == ProcurementStatus.APPROVED && actor != null) {
                existing.setApprovedBy(actor);
            }
            if (newStatus == ProcurementStatus.DELIVERED) {
                existing.setActualDeliveryDate(LocalDate.now());
            }

            return procurementRepository.save(existing);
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
                    ? " Use PATCH /api/procurements/{id}/status/{newStatus} to change it."
                    : "";
            throw new IllegalArgumentException(
                    "Field '" + field + "' cannot be changed through this update"
                            + " (current value: " + current + ")." + hint);
        }
    }

    public void deleteProcurement(Long id) {
        procurementRepository.deleteById(id);
    }
}
