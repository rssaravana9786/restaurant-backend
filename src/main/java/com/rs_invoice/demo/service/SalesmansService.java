package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.Salesmans;
import com.rs_invoice.demo.repository.SalesmansImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SalesmansService {

    @Autowired
    private SalesmansImpl salesmansRepository;

    public Salesmans createSalesman(String companyId, Salesmans salesman) {
        // Validate salesman name uniqueness
        Optional<Salesmans> existingSalesman = salesmansRepository
                .findSalesmanByNameOnCompany(companyId, salesman.getName());

        if (existingSalesman.isPresent()) {
            throw new RuntimeException("Salesman with name " + salesman.getName() + " already exists");
        }

        // Validate phone uniqueness if provided
        if (salesman.getPhone() != null && !salesman.getPhone().isEmpty()) {
            Optional<Salesmans> existingByPhone = salesmansRepository
                    .findSalesmanByPhoneOnCompany(companyId, salesman.getPhone());

            if (existingByPhone.isPresent()) {
                throw new RuntimeException("Salesman with phone " + salesman.getPhone() + " already exists");
            }
        }

        // Validate email uniqueness if provided
        if (salesman.getEmail() != null && !salesman.getEmail().isEmpty()) {
            Optional<Salesmans> existingByEmail = salesmansRepository
                    .findSalesmanByEmailOnCompany(companyId, salesman.getEmail());

            if (existingByEmail.isPresent()) {
                throw new RuntimeException("Salesman with email " + salesman.getEmail() + " already exists");
            }
        }

        // Validate commission percentage
        if (salesman.getCommissionPercentage() < 0 || salesman.getCommissionPercentage() > 100) {
            throw new RuntimeException("Commission percentage must be between 0 and 100");
        }

        // Set default commission if not provided
        if (salesman.getCommissionPercentage() == 0) {
            salesman.setCommissionPercentage(0.0);
        }

        return salesmansRepository.createSalesman(companyId, salesman);
    }

    public List<Salesmans> getAllSalesmen(String companyId) {
        return salesmansRepository.findAllByCompanyId(companyId);
    }

    public Optional<Salesmans> getSalesmanById(String companyId, String salesmanId) {
        return salesmansRepository.findSalesmanByIdOnCompany(companyId, salesmanId);
    }

    public Optional<Salesmans> getSalesmanByName(String companyId, String name) {
        return salesmansRepository.findSalesmanByNameOnCompany(companyId, name);
    }

    public Optional<Salesmans> getSalesmanByPhone(String companyId, String phone) {
        return salesmansRepository.findSalesmanByPhoneOnCompany(companyId, phone);
    }

    public Optional<Salesmans> getSalesmanByEmail(String companyId, String email) {
        return salesmansRepository.findSalesmanByEmailOnCompany(companyId, email);
    }

    public Salesmans updateSalesman(String companyId, String salesmanId, Salesmans updatedSalesman) {
        // Check if salesman exists
        getSalesmanById(companyId, salesmanId)
                .orElseThrow(() -> new RuntimeException("Salesman not found with ID: " + salesmanId));

        // Validate phone uniqueness if changed
        if (updatedSalesman.getPhone() != null && !updatedSalesman.getPhone().isEmpty()) {
            Optional<Salesmans> existingByPhone = salesmansRepository
                    .findSalesmanByPhoneOnCompany(companyId, updatedSalesman.getPhone());

            if (existingByPhone.isPresent() &&
                    !existingByPhone.get().getId().equals(salesmanId)) {
                throw new RuntimeException("Another salesman already has phone: " + updatedSalesman.getPhone());
            }
        }

        // Validate email uniqueness if changed
        if (updatedSalesman.getEmail() != null && !updatedSalesman.getEmail().isEmpty()) {
            Optional<Salesmans> existingByEmail = salesmansRepository
                    .findSalesmanByEmailOnCompany(companyId, updatedSalesman.getEmail());

            if (existingByEmail.isPresent() &&
                    !existingByEmail.get().getId().equals(salesmanId)) {
                throw new RuntimeException("Another salesman already has email: " + updatedSalesman.getEmail());
            }
        }

        // Validate name uniqueness if changed
        Optional<Salesmans> existingByName = salesmansRepository
                .findSalesmanByNameOnCompany(companyId, updatedSalesman.getName());

        if (existingByName.isPresent() &&
                !existingByName.get().getId().equals(salesmanId)) {
            throw new RuntimeException("Another salesman already has name: " + updatedSalesman.getName());
        }

        // Validate commission percentage
        if (updatedSalesman.getCommissionPercentage() < 0 || updatedSalesman.getCommissionPercentage() > 100) {
            throw new RuntimeException("Commission percentage must be between 0 and 100");
        }

        return salesmansRepository.updateSalesman(companyId, salesmanId, updatedSalesman);
    }

    public boolean deleteSalesman(String companyId, String salesmanId) {
        return salesmansRepository.deleteSalesman(companyId, salesmanId);
    }

    public void importSalesmen(String companyId, List<Salesmans> salesmen) {
        // Validate all salesman names are unique in the batch
        long uniqueNames = salesmen.stream()
                .map(Salesmans::getName)
                .distinct()
                .count();

        if (uniqueNames != salesmen.size()) {
            throw new RuntimeException("Duplicate salesman names found in import batch");
        }

        // Check for conflicts with existing salesmen
        for (Salesmans salesman : salesmen) {
            Optional<Salesmans> existing = salesmansRepository
                    .findSalesmanByNameOnCompany(companyId, salesman.getName());

            if (existing.isPresent()) {
                throw new RuntimeException(
                        "Salesman with name " + salesman.getName() + " already exists"
                );
            }

            // Check phone conflicts
            if (salesman.getPhone() != null && !salesman.getPhone().isEmpty()) {
                Optional<Salesmans> existingByPhone = salesmansRepository
                        .findSalesmanByPhoneOnCompany(companyId, salesman.getPhone());

                if (existingByPhone.isPresent()) {
                    throw new RuntimeException(
                            "Salesman with phone " + salesman.getPhone() + " already exists"
                    );
                }
            }

            // Check email conflicts
            if (salesman.getEmail() != null && !salesman.getEmail().isEmpty()) {
                Optional<Salesmans> existingByEmail = salesmansRepository
                        .findSalesmanByEmailOnCompany(companyId, salesman.getEmail());

                if (existingByEmail.isPresent()) {
                    throw new RuntimeException(
                            "Salesman with email " + salesman.getEmail() + " already exists"
                    );
                }
            }

            // Validate commission percentage
            if (salesman.getCommissionPercentage() < 0 || salesman.getCommissionPercentage() > 100) {
                throw new RuntimeException(
                        "Commission percentage must be between 0 and 100 for salesman: " + salesman.getName()
                );
            }
        }

        salesmansRepository.bulkInsert(companyId, salesmen);
    }

    public List<Salesmans> searchSalesmen(String companyId, String searchTerm) {
        List<Salesmans> allSalesmen = getAllSalesmen(companyId);

        return allSalesmen.stream()
                .filter(salesman ->
                        salesman.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                (salesman.getPhone() != null &&
                                        salesman.getPhone().toLowerCase().contains(searchTerm.toLowerCase())) ||
                                (salesman.getEmail() != null &&
                                        salesman.getEmail().toLowerCase().contains(searchTerm.toLowerCase()))
                )
                .toList();
    }

    public List<Salesmans> getSalesmenByCommissionRange(String companyId, double minCommission, double maxCommission) {
        List<Salesmans> allSalesmen = getAllSalesmen(companyId);

        return allSalesmen.stream()
                .filter(salesman ->
                        salesman.getCommissionPercentage() >= minCommission &&
                                salesman.getCommissionPercentage() <= maxCommission
                )
                .toList();
    }
}