package com.foodlink.beneficiary_service.controller;

import com.foodlink.beneficiary_service.entity.Beneficiary;
import com.foodlink.beneficiary_service.service.BeneficiaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")

public class BeneficiaryController {
    @Autowired
    private BeneficiaryService beneficiaryService;

    @GetMapping
    public List<Beneficiary> getBeneficiaries(){
        return beneficiaryService.getAllBeneficiaries();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Beneficiary> getBeneficiaryById(@PathVariable Long id){
        return beneficiaryService.getBeneficiaryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Beneficiary> createBeneficiary(@RequestBody Beneficiary beneficiary) {
        Beneficiary saved = beneficiaryService.createBeneficiary(beneficiary);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Beneficiary> updateBeneficiary(@PathVariable Long id, @RequestBody Beneficiary beneficiary) {
        Beneficiary updated = beneficiaryService.updateBeneficiary(id, beneficiary);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Beneficiary> deleteBeneficiary(@PathVariable Long id) {
        beneficiaryService.deleteBeneficiary(id);
        return ResponseEntity.ok().build();
    }
}
