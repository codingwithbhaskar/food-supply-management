package com.foodlink.procurement_service.service;

import com.foodlink.procurement_service.entity.Procurement;
import com.foodlink.procurement_service.repository.ProcurementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProcurementService {

    @Autowired
    private ProcurementRepository procurementRepository;

    public List<Procurement> getAllProcurements() {
        return procurementRepository.findAll();
    }

    public Optional<Procurement> getProcurementById(Long id) {
        return procurementRepository.findById(id);
    }

    public Procurement createProcurement(Procurement procurement) {
        procurement.setTotalCost(procurement.getQuantity() * procurement.getUnitPrice());
        return procurementRepository.save(procurement);
    }

    public Procurement updateProcurement(Long id, Procurement updatedProcurement) {
        return procurementRepository.findById(id).map(existing -> {
            existing.setFoodItemId(updatedProcurement.getFoodItemId());
            existing.setSupplierName(updatedProcurement.getSupplierName());
            existing.setSupplierContact(updatedProcurement.getSupplierContact());
            existing.setQuantity(updatedProcurement.getQuantity());
            existing.setUnitPrice(updatedProcurement.getUnitPrice());
            existing.setTotalCost(updatedProcurement.getQuantity() * updatedProcurement.getUnitPrice());
            existing.setOrderDate(updatedProcurement.getOrderDate());
            existing.setExpectedDeliveryDate(updatedProcurement.getExpectedDeliveryDate());
            existing.setActualDeliveryDate(updatedProcurement.getActualDeliveryDate());
            existing.setStatus(updatedProcurement.getStatus());
            existing.setApprovedBy(updatedProcurement.getApprovedBy());
            existing.setNotes(updatedProcurement.getNotes());
            return procurementRepository.save(existing);
        }).orElse(null);
    }

    public void deleteProcurement(Long id) {
        procurementRepository.deleteById(id);
    }
}