package com.foodlink.reporting_service.service;
import com.foodlink.reporting_service.exception.ServiceUnavailableException;
import com.foodlink.reporting_service.client.*;
import com.foodlink.reporting_service.dto.*;
import com.foodlink.reporting_service.dto.external.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DetailedReportService {

    private final FoodItemClient foodItemClient;
    private final BeneficiaryClient beneficiaryClient;
    private final InventoryClient inventoryClient;
    private final DistributionClient distributionClient;
    private final ProcurementClient procurementClient;
    private final QualityWastageClient qualityWastageClient;

    public DetailedReportService(FoodItemClient foodItemClient,
                                 BeneficiaryClient beneficiaryClient,
                                 InventoryClient inventoryClient,
                                 DistributionClient distributionClient,
                                 ProcurementClient procurementClient,
                                 QualityWastageClient qualityWastageClient) {
        this.foodItemClient = foodItemClient;
        this.beneficiaryClient = beneficiaryClient;
        this.inventoryClient = inventoryClient;
        this.distributionClient = distributionClient;
        this.procurementClient = procurementClient;
        this.qualityWastageClient = qualityWastageClient;
    }

    public StockAlertReportDTO getStockAlerts(int expiryWarningDays) {
        List<String> unavailable = new ArrayList<>();

        // Previously both of these calls were unguarded, so a single
        // unavailable service turned this endpoint into a 500 while every
        // other report in this class degraded gracefully.
        List<InventoryDTO> inventory = null;
        try {
            inventory = inventoryClient.getAllInventory();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("inventory-service");
        }

        Map<Long, String> foodItemNames = Map.of();
        try {
            foodItemNames = fetchFoodItemNames();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("food-item-service");
        }

        // Null, not an empty list. Without inventory we cannot tell
        // "no alerts" from "could not look", and the caller must be able to.
        if (inventory == null) {
            return new StockAlertReportDTO(ReportMetadata.of(unavailable), null);
        }

        LocalDate today = LocalDate.now();

        List<StockAlertDTO> alerts = new ArrayList<>();

        for (InventoryDTO item : inventory) {
            Long daysUntilExpiry = item.getExpiryDate() != null
                    ? ChronoUnit.DAYS.between(today, item.getExpiryDate())
                    : null;

            StockAlertDTO.AlertType alertType = determineAlertType(item, daysUntilExpiry, expiryWarningDays);
            if (alertType == null) {
                continue;
            }

            alerts.add(new StockAlertDTO(
                    item.getId(),
                    item.getFoodItemId(),
                    foodItemNames.getOrDefault(item.getFoodItemId(), "Unknown"),
                    item.getBatchNumber(),
                    item.getQuantity(),
                    item.getMinStockLevel(),
                    item.getExpiryDate(),
                    daysUntilExpiry,
                    alertType,
                    determineSeverity(alertType, daysUntilExpiry)
            ));
        }

        alerts.sort(Comparator.comparing(StockAlertDTO::severity).reversed());
        return new StockAlertReportDTO(ReportMetadata.of(unavailable), alerts);
    }

    public WastageSummaryDTO getWastageSummary() {
        List<String> unavailable = new ArrayList<>();
        List<WastageRecordDTO> records = List.of();
        Map<Long, String> foodItemNames = Map.of();

        try {
            records = qualityWastageClient.getAllWastageRecords();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("quality-wastage-service");
        }

        try {
            foodItemNames = fetchFoodItemNames();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("food-item-service");
        }

        double totalQuantity = sumDouble(records, WastageRecordDTO::getQuantityWasted);
        double totalLoss = sumDouble(records, WastageRecordDTO::getEstimatedLossValue);

        Map<String, WastageSummaryDTO.ReasonBreakdown> breakdown = buildReasonBreakdown(records, totalQuantity);
        String mostCommonReason = findMostCommonReason(records);
        List<WastageSummaryDTO.TopWastedItem> topItems = buildTopWastedItems(records, foodItemNames);

        return new WastageSummaryDTO(
                ReportMetadata.of(unavailable),
                totalQuantity,
                totalLoss,
                records.size(),
                breakdown,
                mostCommonReason,
                topItems
        );
    }

    public BeneficiaryReportDTO getBeneficiaryReport() {
        List<String> unavailable = new ArrayList<>();
        List<BeneficiaryDTO> beneficiaries = List.of();

        try {
            beneficiaries = beneficiaryClient.getAllBeneficiaries();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("beneficiary-service");
        }

        long active = beneficiaries.stream()
                .filter(b -> Boolean.TRUE.equals(b.getIsActive()))
                .count();

        Map<String, Long> byCategory = countBy(beneficiaries, BeneficiaryDTO::getCategory);
        Map<String, Long> byEligibility = countBy(beneficiaries, BeneficiaryDTO::getEligibilityStatus);
        Map<String, Long> byLocation = countBy(beneficiaries, BeneficiaryDTO::getLocation);

        double totalCalorieDemand = beneficiaries.stream()
                .filter(b -> Boolean.TRUE.equals(b.getIsActive()))
                .filter(b -> b.getDailyCalorieRequirement() != null)
                .mapToDouble(BeneficiaryDTO::getDailyCalorieRequirement)
                .sum();

        Double averageCalories = active > 0 ? totalCalorieDemand / active : 0.0;

        return new BeneficiaryReportDTO(
                ReportMetadata.of(unavailable),
                (long) beneficiaries.size(),
                active,
                byCategory,
                byEligibility,
                byLocation,
                totalCalorieDemand,
                round(averageCalories)
        );
    }

    public FoodItemReportDTO getFoodItemReport() {
        List<String> unavailable = new ArrayList<>();

        List<FoodItemDTO> foodItems = List.of();
        List<InventoryDTO> inventory = List.of();
        List<ProcurementDTO> procurements = List.of();
        List<DistributionDTO> distributions = List.of();
        List<WastageRecordDTO> wastage = List.of();

        try {
            foodItems = foodItemClient.getAllFoodItems();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("food-item-service");
        }
        try {
            inventory = inventoryClient.getAllInventory();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("inventory-service");
        }
        try {
            procurements = procurementClient.getAllProcurements();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("procurement-service");
        }
        try {
            distributions = distributionClient.getAllDistributions();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("distribution-service");
        }
        try {
            wastage = qualityWastageClient.getAllWastageRecords();
        } catch (ServiceUnavailableException ex) {
            unavailable.add("quality-wastage-service");
        }

        // Count only what actually happened. Every row was summed regardless of
        // status, so a cancelled order counted as procured, a failed delivery
        // counted as distributed, and expired batches counted as available --
        // which also made this report disagree with inventory-service's own
        // /total-available endpoint and with the dashboard's delivered-only total.
        // The percentages below divide by procured, so they were wrong too.
        List<InventoryDTO> availableStock = inventory.stream()
                .filter(i -> "AVAILABLE".equals(i.getStatus()))
                .toList();
        List<ProcurementDTO> deliveredProcurements = procurements.stream()
                .filter(p -> "DELIVERED".equals(p.getStatus()))
                .toList();
        List<DistributionDTO> deliveredDistributions = distributions.stream()
                .filter(d -> "DELIVERED".equals(d.getStatus()))
                .toList();

        Map<Long, Double> stockByItem = sumByFoodItem(availableStock, InventoryDTO::getFoodItemId, InventoryDTO::getQuantity);
        Map<Long, Double> procuredByItem = sumByFoodItem(deliveredProcurements, ProcurementDTO::getFoodItemId, ProcurementDTO::getQuantity);
        Map<Long, Double> distributedByItem = sumByFoodItem(deliveredDistributions, DistributionDTO::getFoodItemId, DistributionDTO::getQuantity);
        Map<Long, Double> wastedByItem = sumByFoodItem(wastage, WastageRecordDTO::getFoodItemId, WastageRecordDTO::getQuantityWasted);

        List<FoodItemReportDTO.FoodItemMetrics> metrics = new ArrayList<>();

        for (FoodItemDTO item : foodItems) {
            double procured = procuredByItem.getOrDefault(item.getId(), 0.0);
            double distributed = distributedByItem.getOrDefault(item.getId(), 0.0);
            double wasted = wastedByItem.getOrDefault(item.getId(), 0.0);
            double stock = stockByItem.getOrDefault(item.getId(), 0.0);

            Double wastagePercentage = procured > 0 ? round((wasted / procured) * 100) : 0.0;
            Double utilisationPercentage = procured > 0 ? round((distributed / procured) * 100) : 0.0;

            metrics.add(new FoodItemReportDTO.FoodItemMetrics(
                    item.getId(),
                    item.getName(),
                    item.getCategory(),
                    stock,
                    procured,
                    distributed,
                    wasted,
                    wastagePercentage,
                    utilisationPercentage
            ));
        }

        return new FoodItemReportDTO(ReportMetadata.of(unavailable), metrics);
    }

    // ---------- helpers ----------

    private Map<Long, String> fetchFoodItemNames() {
        return foodItemClient.getAllFoodItems().stream()
                .collect(Collectors.toMap(
                        FoodItemDTO::getId,
                        FoodItemDTO::getName,
                        (existing, duplicate) -> existing));
    }

    private StockAlertDTO.AlertType determineAlertType(InventoryDTO item, Long daysUntilExpiry, int warningDays) {
        if ("DEPLETED".equals(item.getStatus())) {
            return StockAlertDTO.AlertType.DEPLETED;
        }
        if ("EXPIRED".equals(item.getStatus()) || (daysUntilExpiry != null && daysUntilExpiry < 0)) {
            return StockAlertDTO.AlertType.EXPIRED;
        }
        if (daysUntilExpiry != null && daysUntilExpiry <= warningDays) {
            return StockAlertDTO.AlertType.EXPIRING_SOON;
        }
        if ("LOW_STOCK".equals(item.getStatus())) {
            return StockAlertDTO.AlertType.LOW_STOCK;
        }
        return null;
    }

    private StockAlertDTO.Severity determineSeverity(StockAlertDTO.AlertType alertType, Long daysUntilExpiry) {
        return switch (alertType) {
            case EXPIRED, DEPLETED -> StockAlertDTO.Severity.CRITICAL;
            case EXPIRING_SOON -> (daysUntilExpiry != null && daysUntilExpiry <= 7)
                    ? StockAlertDTO.Severity.CRITICAL
                    : StockAlertDTO.Severity.WARNING;
            case LOW_STOCK -> StockAlertDTO.Severity.WARNING;
        };
    }

    private Map<String, WastageSummaryDTO.ReasonBreakdown> buildReasonBreakdown(
            List<WastageRecordDTO> records, double totalQuantity) {

        Map<String, List<WastageRecordDTO>> grouped = records.stream()
                .filter(w -> w.getReason() != null)
                .collect(Collectors.groupingBy(WastageRecordDTO::getReason));

        Map<String, WastageSummaryDTO.ReasonBreakdown> breakdown = new LinkedHashMap<>();
        grouped.forEach((reason, list) -> {
            double quantity = sumDouble(list, WastageRecordDTO::getQuantityWasted);
            double loss = sumDouble(list, WastageRecordDTO::getEstimatedLossValue);
            double percentage = totalQuantity > 0 ? round((quantity / totalQuantity) * 100) : 0.0;
            breakdown.put(reason, new WastageSummaryDTO.ReasonBreakdown(
                    (long) list.size(), quantity, loss, percentage));
        });
        return breakdown;
    }

    private String findMostCommonReason(List<WastageRecordDTO> records) {
        return records.stream()
                .filter(w -> w.getReason() != null)
                .collect(Collectors.groupingBy(WastageRecordDTO::getReason, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private List<WastageSummaryDTO.TopWastedItem> buildTopWastedItems(
            List<WastageRecordDTO> records, Map<Long, String> foodItemNames) {

        Map<Long, Double> quantityByItem = sumByFoodItem(
                records, WastageRecordDTO::getFoodItemId, WastageRecordDTO::getQuantityWasted);
        Map<Long, Double> lossByItem = sumByFoodItem(
                records, WastageRecordDTO::getFoodItemId, WastageRecordDTO::getEstimatedLossValue);

        return quantityByItem.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(5)
                .map(entry -> new WastageSummaryDTO.TopWastedItem(
                        entry.getKey(),
                        foodItemNames.getOrDefault(entry.getKey(), "Unknown"),
                        entry.getValue(),
                        lossByItem.getOrDefault(entry.getKey(), 0.0)))
                .toList();
    }

    private <T> Map<Long, Double> sumByFoodItem(List<T> items,
                                                Function<T, Long> idExtractor,
                                                Function<T, Double> valueExtractor) {
        Map<Long, Double> result = new HashMap<>();
        for (T item : items) {
            Long id = idExtractor.apply(item);
            Double value = valueExtractor.apply(item);
            if (id != null && value != null) {
                result.merge(id, value, Double::sum);
            }
        }
        return result;
    }

    private <T> Map<String, Long> countBy(List<T> items, Function<T, String> keyExtractor) {
        return items.stream()
                .map(keyExtractor)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()));
    }

    private <T> double sumDouble(List<T> items, Function<T, Double> extractor) {
        return items.stream()
                .map(extractor)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();
    }

    private Double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
