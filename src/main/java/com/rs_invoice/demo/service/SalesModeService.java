package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.SalesMode;
import com.rs_invoice.demo.repository.SalesModeImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class SalesModeService {

    @Autowired
    private SalesModeImpl salesModeRepository;

    public SalesMode createSalesMode(String companyId, SalesMode salesMode) {
        // Validate sales mode name uniqueness
        Optional<SalesMode> existingSalesMode = salesModeRepository
                .findSalesModeByNameOnCompany(companyId, salesMode.getName());

        if (existingSalesMode.isPresent()) {
            throw new RuntimeException("Sales mode with name " + salesMode.getName() + " already exists");
        }

        // Validate tax percentage
        if (salesMode.getTaxPercentage() < 0 || salesMode.getTaxPercentage() > 100) {
            throw new RuntimeException("Tax percentage must be between 0 and 100");
        }

        // Set default tax percentage if not provided
        if (salesMode.getTaxPercentage() == 0) {
            salesMode.setTaxPercentage(0.0);
        }

        return salesModeRepository.createSalesMode(companyId, salesMode);
    }

    public List<SalesMode> getAllSalesModes(String companyId) {
        List<SalesMode> salesModes = salesModeRepository.findAllByCompanyId(companyId);
        // Sort by name
        return salesModes.stream()
                .sorted(Comparator.comparing(SalesMode::getName))
                .toList();
    }

    public Optional<SalesMode> getSalesModeById(String companyId, String salesModeId) {
        return salesModeRepository.findSalesModeByIdOnCompany(companyId, salesModeId);
    }

    public Optional<SalesMode> getSalesModeByName(String companyId, String name) {
        return salesModeRepository.findSalesModeByNameOnCompany(companyId, name);
    }

    public SalesMode updateSalesMode(String companyId, String salesModeId, SalesMode updatedSalesMode) {
        // Check if sales mode exists
        getSalesModeById(companyId, salesModeId)
                .orElseThrow(() -> new RuntimeException("Sales mode not found with ID: " + salesModeId));

        // Check if new name conflicts with other sales modes
        Optional<SalesMode> existingWithSameName = salesModeRepository
                .findSalesModeByNameOnCompany(companyId, updatedSalesMode.getName());

        if (existingWithSameName.isPresent() &&
                !existingWithSameName.get().getId().equals(salesModeId)) {
            throw new RuntimeException("Another sales mode already has name: " + updatedSalesMode.getName());
        }

        // Validate tax percentage
        if (updatedSalesMode.getTaxPercentage() < 0 || updatedSalesMode.getTaxPercentage() > 100) {
            throw new RuntimeException("Tax percentage must be between 0 and 100");
        }

        return salesModeRepository.updateSalesMode(companyId, salesModeId, updatedSalesMode);
    }

    public boolean deleteSalesMode(String companyId, String salesModeId) {
        // Check if sales mode is being used (you might want to add this check)
        return salesModeRepository.deleteSalesMode(companyId, salesModeId);
    }

    public void importSalesModes(String companyId, List<SalesMode> salesModes) {
        // Validate all sales mode names are unique in the batch
        long uniqueNames = salesModes.stream()
                .map(SalesMode::getName)
                .distinct()
                .count();

        if (uniqueNames != salesModes.size()) {
            throw new RuntimeException("Duplicate sales mode names found in import batch");
        }

        // Check for conflicts with existing sales modes
        for (SalesMode salesMode : salesModes) {
            Optional<SalesMode> existing = salesModeRepository
                    .findSalesModeByNameOnCompany(companyId, salesMode.getName());

            if (existing.isPresent()) {
                throw new RuntimeException(
                        "Sales mode with name " + salesMode.getName() + " already exists"
                );
            }

            // Validate tax percentage
            if (salesMode.getTaxPercentage() < 0 || salesMode.getTaxPercentage() > 100) {
                throw new RuntimeException(
                        "Tax percentage must be between 0 and 100 for sales mode: " + salesMode.getName()
                );
            }
        }

        salesModeRepository.bulkInsert(companyId, salesModes);
    }

    public List<SalesMode> searchSalesModes(String companyId, String searchTerm) {
        List<SalesMode> allSalesModes = getAllSalesModes(companyId);

        return allSalesModes.stream()
                .filter(salesMode ->
                        salesMode.getName().toLowerCase().contains(searchTerm.toLowerCase())
                )
                .toList();
    }

    public List<SalesMode> getSalesModesByTaxRange(String companyId, double minTax, double maxTax) {
        if (minTax < 0 || maxTax > 100 || minTax > maxTax) {
            throw new RuntimeException("Invalid tax range. Min must be >= 0, Max must be <= 100, and Min must be <= Max");
        }

        return salesModeRepository.findSalesModesByTaxRange(companyId, minTax, maxTax);
    }

    public SalesMode getDefaultSalesMode(String companyId) {
        List<SalesMode> allSalesModes = getAllSalesModes(companyId);

        // Look for "Dine In" or "Take Away" as default
        Optional<SalesMode> dineIn = allSalesModes.stream()
                .filter(sm -> "Dine In".equalsIgnoreCase(sm.getName()))
                .findFirst();

        if (dineIn.isPresent()) {
            return dineIn.get();
        }

        Optional<SalesMode> takeAway = allSalesModes.stream()
                .filter(sm -> "Take Away".equalsIgnoreCase(sm.getName()))
                .findFirst();

        if (takeAway.isPresent()) {
            return takeAway.get();
        }

        // Return first sales mode if no default found
        return allSalesModes.isEmpty() ? null : allSalesModes.get(0);
    }

    public double getAverageTaxPercentage(String companyId) {
        List<SalesMode> allSalesModes = getAllSalesModes(companyId);

        if (allSalesModes.isEmpty()) {
            return 0.0;
        }

        double totalTax = allSalesModes.stream()
                .mapToDouble(SalesMode::getTaxPercentage)
                .sum();

        return totalTax / allSalesModes.size();
    }
}