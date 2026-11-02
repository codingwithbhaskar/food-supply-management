package com.foodlink.reporting_service.service;
import com.foodlink.reporting_service.exception.ServiceUnavailableException;
import com.foodlink.reporting_service.client.*;
import com.foodlink.reporting_service.dto.DashboardSummaryDTO;
import com.foodlink.reporting_service.dto.ReportMetadata;
import com.foodlink.reporting_service.dto.external.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardReportService {

    private final FoodItemClient foodItemClient;
    private final BeneficiaryClient beneficiaryClient;
    private final InventoryClient inventoryClient;
    private final DistributionClient distributionClient;
    private final ProcurementClient procurementClient;
    private final NutritionProgrammeClient nutritionProgrammeClient;
    private final QualityWastageClient qualityWastageClient;

    public DashboardReportService(FoodItemClient foodItemClient,
                                  BeneficiaryClient beneficiaryClient,
                                  InventoryClient inventoryClient,
                                  DistributionClient distributionClient,
                                  ProcurementClient procurementClient,
                                  NutritionProgrammeClient nutritionProgrammeClient,
                                  QualityWastageClient qualityWastageClient) {
        this.foodItemClient = foodItemClient;
        this.beneficiaryClient = beneficiaryClient;
        this.inventoryClient = inventoryClient;
        this.distributionClient = distributionClient;
        this.procurementClient = procurementClient;
        this.nutritionProgrammeClient = nutritionProgrammeClient;
        this.qualityWastageClient = qualityWastageClient;
    }

    public DashboardSummaryDTO getDashboardSummary() {
        List<String> unavailable = new ArrayList<>();

        DashboardSummaryDTO.FoodItemStats foodItems = safely(unavailable, "food-item-service",
                this::buildFoodItemStats);

        DashboardSummaryDTO.BeneficiaryStats beneficiaries = safely(unavailable, "beneficiary-service",
                this::buildBeneficiaryStats);

        DashboardSummaryDTO.StockStats stock = safely(unavailable, "inventory-service",
                this::buildStockStats);

        DashboardSummaryDTO.DistributionStats distributions = safely(unavailable, "distribution-service",
                this::buildDistributionStats);

        DashboardSummaryDTO.ProcurementStats procurements = safely(unavailable, "procurement-service",
                this::buildProcurementStats);

        DashboardSummaryDTO.ProgrammeStats programmes = safely(unavailable, "nutrition-programme-service",
                this::buildProgrammeStats);

        DashboardSummaryDTO.WastageStats wastage = safely(unavailable, "quality-wastage-service",
                this::buildWastageStats);

        return new DashboardSummaryDTO(
                ReportMetadata.of(unavailable),
                foodItems,
                beneficiaries,
                stock,
                distributions,
                procurements,
                programmes,
                wastage
        );
    }

    private <T> T safely(List<String> unavailable, String serviceName, java.util.function.Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (ServiceUnavailableException ex) {
            unavailable.add(serviceName);
            return null;
        }
    }

    private DashboardSummaryDTO.FoodItemStats buildFoodItemStats() {
        List<FoodItemDTO> all = foodItemClient.getAllFoodItems();
        long active = all.stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsActive()))
                .count();
        return new DashboardSummaryDTO.FoodItemStats((long) all.size(), active);
    }

    private DashboardSummaryDTO.BeneficiaryStats buildBeneficiaryStats() {
        List<BeneficiaryDTO> all = beneficiaryClient.getAllBeneficiaries();
        long active = all.stream()
                .filter(b -> Boolean.TRUE.equals(b.getIsActive()))
                .count();
        long eligible = all.stream()
                .filter(b -> "ELIGIBLE".equals(b.getEligibilityStatus()))
                .count();
        return new DashboardSummaryDTO.BeneficiaryStats((long) all.size(), active, eligible);
    }

    private DashboardSummaryDTO.StockStats buildStockStats() {
        List<InventoryDTO> all = inventoryClient.getAllInventory();
        long lowStock = all.stream()
                .filter(i -> "LOW_STOCK".equals(i.getStatus()))
                .count();
        long expired = all.stream()
                .filter(i -> "EXPIRED".equals(i.getStatus()))
                .count();
        double totalQuantity = all.stream()
                .filter(i -> i.getQuantity() != null)
                .mapToDouble(InventoryDTO::getQuantity)
                .sum();
        return new DashboardSummaryDTO.StockStats((long) all.size(), lowStock, expired, totalQuantity);
    }

    private DashboardSummaryDTO.DistributionStats buildDistributionStats() {
        List<DistributionDTO> all = distributionClient.getAllDistributions();
        long delivered = all.stream()
                .filter(d -> "DELIVERED".equals(d.getStatus()))
                .count();
        long pending = all.stream()
                .filter(d -> "PLANNED".equals(d.getStatus()) || "DISPATCHED".equals(d.getStatus()))
                .count();
        double totalDistributed = all.stream()
                .filter(d -> "DELIVERED".equals(d.getStatus()) && d.getQuantity() != null)
                .mapToDouble(DistributionDTO::getQuantity)
                .sum();
        return new DashboardSummaryDTO.DistributionStats((long) all.size(), delivered, pending, totalDistributed);
    }

    private DashboardSummaryDTO.ProcurementStats buildProcurementStats() {
        List<ProcurementDTO> all = procurementClient.getAllProcurements();

        // Money actually spent: orders that reached DELIVERED.
        double deliveredCost = all.stream()
                .filter(p -> "DELIVERED".equals(p.getStatus()) && p.getTotalCost() != null)
                .mapToDouble(ProcurementDTO::getTotalCost)
                .sum();

        // Money committed: everything not cancelled, delivered or not.
        // Reporting only the delivered figure under the name "totalCost"
        // made a dashboard with two live orders read as zero spend.
        double committedCost = all.stream()
                .filter(p -> !"CANCELLED".equals(p.getStatus()) && p.getTotalCost() != null)
                .mapToDouble(ProcurementDTO::getTotalCost)
                .sum();

        long overdue = procurementClient.getOverdueOrders().size();
        return new DashboardSummaryDTO.ProcurementStats(
                (long) all.size(), deliveredCost, committedCost, overdue);
    }

    private DashboardSummaryDTO.ProgrammeStats buildProgrammeStats() {
        List<NutritionProgrammeDTO> all = nutritionProgrammeClient.getAllProgrammes();
        long active = all.stream()
                .filter(p -> "ACTIVE".equals(p.getStatus()))
                .count();
        return new DashboardSummaryDTO.ProgrammeStats((long) all.size(), active);
    }

    private DashboardSummaryDTO.WastageStats buildWastageStats() {
        List<WastageRecordDTO> all = qualityWastageClient.getAllWastageRecords();
        double totalWasted = all.stream()
                .filter(w -> w.getQuantityWasted() != null)
                .mapToDouble(WastageRecordDTO::getQuantityWasted)
                .sum();
        double totalLoss = all.stream()
                .filter(w -> w.getEstimatedLossValue() != null)
                .mapToDouble(WastageRecordDTO::getEstimatedLossValue)
                .sum();
        return new DashboardSummaryDTO.WastageStats(totalWasted, totalLoss, (long) all.size());
    }
}

