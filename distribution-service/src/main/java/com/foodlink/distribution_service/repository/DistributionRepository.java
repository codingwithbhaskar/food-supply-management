package com.foodlink.distribution_service.repository;

import com.foodlink.distribution_service.entity.Distribution;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistributionRepository extends JpaRepository<Distribution,Long> {
}
