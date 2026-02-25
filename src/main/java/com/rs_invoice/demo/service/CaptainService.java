package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.Captain;
import com.rs_invoice.demo.repository.CaptainImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class CaptainService {

    @Autowired
    private CaptainImpl captainRepository;

    public Captain createCaptain(String companyId, Captain captain) {
        // Validate captain name uniqueness
        Optional<Captain> existingCaptain = captainRepository
                .findCaptainByNameOnCompany(companyId, captain.getName());

        if (existingCaptain.isPresent()) {
            throw new RuntimeException("Captain with name " + captain.getName() + " already exists");
        }

        // Validate phone uniqueness if provided
        if (captain.getPhone() != null && !captain.getPhone().isEmpty()) {
            Optional<Captain> existingByPhone = captainRepository
                    .findCaptainByPhoneOnCompany(companyId, captain.getPhone());

            if (existingByPhone.isPresent()) {
                throw new RuntimeException("Captain with phone " + captain.getPhone() + " already exists");
            }
        }

        // Validate email uniqueness if provided
        if (captain.getEmail() != null && !captain.getEmail().isEmpty()) {
            Optional<Captain> existingByEmail = captainRepository
                    .findCaptainByEmailOnCompany(companyId, captain.getEmail());

            if (existingByEmail.isPresent()) {
                throw new RuntimeException("Captain with email " + captain.getEmail() + " already exists");
            }
        }

        // Validate commission percentage
        if (captain.getCommissionPercentage() < 0 || captain.getCommissionPercentage() > 100) {
            throw new RuntimeException("Commission percentage must be between 0 and 100");
        }

        // Set default commission if not provided
        if (captain.getCommissionPercentage() == 0) {
            captain.setCommissionPercentage(0.0);
        }

        return captainRepository.createCaptain(companyId, captain);
    }

    public List<Captain> getAllCaptains(String companyId) {
        List<Captain> captains = captainRepository.findAllByCompanyId(companyId);
        // Sort by name
        return captains.stream()
                .sorted(Comparator.comparing(Captain::getName))
                .toList();
    }

    public Optional<Captain> getCaptainById(String companyId, String captainId) {
        return captainRepository.findCaptainByIdOnCompany(companyId, captainId);
    }

    public Optional<Captain> getCaptainByName(String companyId, String name) {
        return captainRepository.findCaptainByNameOnCompany(companyId, name);
    }

    public Optional<Captain> getCaptainByPhone(String companyId, String phone) {
        return captainRepository.findCaptainByPhoneOnCompany(companyId, phone);
    }

    public Optional<Captain> getCaptainByEmail(String companyId, String email) {
        return captainRepository.findCaptainByEmailOnCompany(companyId, email);
    }

    public Captain updateCaptain(String companyId, String captainId, Captain updatedCaptain) {
        // Check if captain exists
        getCaptainById(companyId, captainId)
                .orElseThrow(() -> new RuntimeException("Captain not found with ID: " + captainId));

        // Validate phone uniqueness if changed
        if (updatedCaptain.getPhone() != null && !updatedCaptain.getPhone().isEmpty()) {
            Optional<Captain> existingByPhone = captainRepository
                    .findCaptainByPhoneOnCompany(companyId, updatedCaptain.getPhone());

            if (existingByPhone.isPresent() &&
                    !existingByPhone.get().getId().equals(captainId)) {
                throw new RuntimeException("Another captain already has phone: " + updatedCaptain.getPhone());
            }
        }

        // Validate email uniqueness if changed
        if (updatedCaptain.getEmail() != null && !updatedCaptain.getEmail().isEmpty()) {
            Optional<Captain> existingByEmail = captainRepository
                    .findCaptainByEmailOnCompany(companyId, updatedCaptain.getEmail());

            if (existingByEmail.isPresent() &&
                    !existingByEmail.get().getId().equals(captainId)) {
                throw new RuntimeException("Another captain already has email: " + updatedCaptain.getEmail());
            }
        }

        // Validate name uniqueness if changed
        Optional<Captain> existingByName = captainRepository
                .findCaptainByNameOnCompany(companyId, updatedCaptain.getName());

        if (existingByName.isPresent() &&
                !existingByName.get().getId().equals(captainId)) {
            throw new RuntimeException("Another captain already has name: " + updatedCaptain.getName());
        }

        // Validate commission percentage
        if (updatedCaptain.getCommissionPercentage() < 0 || updatedCaptain.getCommissionPercentage() > 100) {
            throw new RuntimeException("Commission percentage must be between 0 and 100");
        }

        return captainRepository.updateCaptain(companyId, captainId, updatedCaptain);
    }

    public boolean deleteCaptain(String companyId, String captainId) {
        return captainRepository.deleteCaptain(companyId, captainId);
    }

    public void importCaptains(String companyId, List<Captain> captains) {
        // Validate all captain names are unique in the batch
        long uniqueNames = captains.stream()
                .map(Captain::getName)
                .distinct()
                .count();

        if (uniqueNames != captains.size()) {
            throw new RuntimeException("Duplicate captain names found in import batch");
        }

        // Check for conflicts with existing captains
        for (Captain captain : captains) {
            Optional<Captain> existing = captainRepository
                    .findCaptainByNameOnCompany(companyId, captain.getName());

            if (existing.isPresent()) {
                throw new RuntimeException(
                        "Captain with name " + captain.getName() + " already exists"
                );
            }

            // Check phone conflicts
            if (captain.getPhone() != null && !captain.getPhone().isEmpty()) {
                Optional<Captain> existingByPhone = captainRepository
                        .findCaptainByPhoneOnCompany(companyId, captain.getPhone());

                if (existingByPhone.isPresent()) {
                    throw new RuntimeException(
                            "Captain with phone " + captain.getPhone() + " already exists"
                    );
                }
            }

            // Check email conflicts
            if (captain.getEmail() != null && !captain.getEmail().isEmpty()) {
                Optional<Captain> existingByEmail = captainRepository
                        .findCaptainByEmailOnCompany(companyId, captain.getEmail());

                if (existingByEmail.isPresent()) {
                    throw new RuntimeException(
                            "Captain with email " + captain.getEmail() + " already exists"
                    );
                }
            }

            // Validate commission percentage
            if (captain.getCommissionPercentage() < 0 || captain.getCommissionPercentage() > 100) {
                throw new RuntimeException(
                        "Commission percentage must be between 0 and 100 for captain: " + captain.getName()
                );
            }
        }

        captainRepository.bulkInsert(companyId, captains);
    }

    public List<Captain> searchCaptains(String companyId, String searchTerm) {
        return captainRepository.searchCaptainsByName(companyId, searchTerm);
    }

    public List<Captain> getCaptainsByCommissionRange(String companyId, double minCommission, double maxCommission) {
        if (minCommission < 0 || maxCommission > 100 || minCommission > maxCommission) {
            throw new RuntimeException("Invalid commission range. Min must be >= 0, Max must be <= 100, and Min must be <= Max");
        }

        return captainRepository.findCaptainsByCommissionRange(companyId, minCommission, maxCommission);
    }

    public List<Captain> getCaptainsWithHighCommission(String companyId, double minCommission) {
        return getCaptainsByCommissionRange(companyId, minCommission, 100);
    }

    public List<Captain> getCaptainsWithLowCommission(String companyId, double maxCommission) {
        return getCaptainsByCommissionRange(companyId, 0, maxCommission);
    }

    public Captain getCaptainWithHighestCommission(String companyId) {
        List<Captain> allCaptains = getAllCaptains(companyId);

        return allCaptains.stream()
                .max(Comparator.comparingDouble(Captain::getCommissionPercentage))
                .orElse(null);
    }

    public Captain getCaptainWithLowestCommission(String companyId) {
        List<Captain> allCaptains = getAllCaptains(companyId);

        return allCaptains.stream()
                .min(Comparator.comparingDouble(Captain::getCommissionPercentage))
                .orElse(null);
    }

    public double getAverageCommission(String companyId) {
        List<Captain> allCaptains = getAllCaptains(companyId);

        if (allCaptains.isEmpty()) {
            return 0.0;
        }

        double totalCommission = allCaptains.stream()
                .mapToDouble(Captain::getCommissionPercentage)
                .sum();

        return totalCommission / allCaptains.size();
    }

    public List<Captain> getCaptainsWithContactInfo(String companyId) {
        List<Captain> allCaptains = getAllCaptains(companyId);

        return allCaptains.stream()
                .filter(captain ->
                        (captain.getPhone() != null && !captain.getPhone().isEmpty()) ||
                                (captain.getEmail() != null && !captain.getEmail().isEmpty())
                )
                .toList();
    }
}