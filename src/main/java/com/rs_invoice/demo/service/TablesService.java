package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.Tables;
import com.rs_invoice.demo.repository.TablesImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class TablesService {

    @Autowired
    private TablesImpl tablesRepository;

    public Tables createTable(String companyId, Tables table) {
        // Validate table name uniqueness
        Optional<Tables> existingTable = tablesRepository
                .findTableByNameOnCompany(companyId, table.getName());

        if (existingTable.isPresent()) {
            throw new RuntimeException("Table with name " + table.getName() + " already exists");
        }

        // Validate capacity
        if (table.getCapacity() <= 0) {
            throw new RuntimeException("Table capacity must be greater than 0");
        }

        // Validate status
        if (table.getStatus() == null || table.getStatus().isEmpty()) {
            table.setStatus("Available");
        }

        // Validate status is one of allowed values
        if (isValidStatus(table.getStatus())) {
            throw new RuntimeException("Invalid table status. Allowed values: Available, Occupied, Reserved, Maintenance");
        }

        return tablesRepository.createTable(companyId, table);
    }

    public List<Tables> getAllTables(String companyId) {
        List<Tables> tables = tablesRepository.findAllByCompanyId(companyId);
        // Sort by name
        return tables.stream()
                .sorted(Comparator.comparing(Tables::getName))
                .toList();
    }

    public Optional<Tables> getTableById(String companyId, String tableId) {
        return tablesRepository.findTableByIdOnCompany(companyId, tableId);
    }

    public Optional<Tables> getTableByName(String companyId, String name) {
        return tablesRepository.findTableByNameOnCompany(companyId, name);
    }

    public Tables updateTable(String companyId, String tableId, Tables updatedTable) {
        // Check if table exists
        getTableById(companyId, tableId)
                .orElseThrow(() -> new RuntimeException("Table not found with ID: " + tableId));

        // Check if new name conflicts with other tables
        Optional<Tables> existingWithSameName = tablesRepository
                .findTableByNameOnCompany(companyId, updatedTable.getName());

        if (existingWithSameName.isPresent() &&
                !existingWithSameName.get().getId().equals(tableId)) {
            throw new RuntimeException("Another table already has name: " + updatedTable.getName());
        }

        // Validate capacity
        if (updatedTable.getCapacity() <= 0) {
            throw new RuntimeException("Table capacity must be greater than 0");
        }

        // Validate status
        if (isValidStatus(updatedTable.getStatus())) {
            throw new RuntimeException("Invalid table status. Allowed values: Available, Occupied, Reserved, Maintenance");
        }

        return tablesRepository.updateTable(companyId, tableId, updatedTable);
    }

    public boolean deleteTable(String companyId, String tableId) {
        return tablesRepository.deleteTable(companyId, tableId);
    }

    public void importTables(String companyId, List<Tables> tables) {
        // Validate all table names are unique in the batch
        long uniqueNames = tables.stream()
                .map(Tables::getName)
                .distinct()
                .count();

        if (uniqueNames != tables.size()) {
            throw new RuntimeException("Duplicate table names found in import batch");
        }

        // Check for conflicts with existing tables
        for (Tables table : tables) {
            Optional<Tables> existing = tablesRepository
                    .findTableByNameOnCompany(companyId, table.getName());

            if (existing.isPresent()) {
                throw new RuntimeException(
                        "Table with name " + table.getName() + " already exists"
                );
            }

            // Validate capacity
            if (table.getCapacity() <= 0) {
                throw new RuntimeException(
                        "Table capacity must be greater than 0 for table: " + table.getName()
                );
            }

            // Validate status
            if (table.getStatus() == null || table.getStatus().isEmpty()) {
                table.setStatus("Available");
            }

            if (isValidStatus(table.getStatus())) {
                throw new RuntimeException(
                        "Invalid table status for table: " + table.getName() +
                                ". Allowed values: Available, Occupied, Reserved, Maintenance"
                );
            }
        }

        tablesRepository.bulkInsert(companyId, tables);
    }

    public List<Tables> searchTables(String companyId, String searchTerm) {
        return tablesRepository.searchTablesByName(companyId, searchTerm);
    }

    public List<Tables> getTablesByStatus(String companyId, String status) {
        if (isValidStatus(status)) {
            throw new RuntimeException("Invalid table status");
        }

        return tablesRepository.findTablesByStatus(companyId, status);
    }

    public List<Tables> getAvailableTables(String companyId) {
        return tablesRepository.findAvailableTables(companyId);
    }

    public List<Tables> getOccupiedTables(String companyId) {
        return tablesRepository.findOccupiedTables(companyId);
    }

    public List<Tables> getReservedTables(String companyId) {
        return tablesRepository.findReservedTables(companyId);
    }

    public List<Tables> getTablesByCapacityRange(String companyId, int minCapacity, int maxCapacity) {
        if (minCapacity < 1 || maxCapacity < minCapacity) {
            throw new RuntimeException("Invalid capacity range");
        }

        return tablesRepository.findTablesByCapacityRange(companyId, minCapacity, maxCapacity);
    }

    public boolean updateTableStatus(String companyId, String tableId, String status) {
        if (isValidStatus(status)) {
            throw new RuntimeException("Invalid table status");
        }

        // Check if table exists
        getTableById(companyId, tableId)
                .orElseThrow(() -> new RuntimeException("Table not found with ID: " + tableId));

        return tablesRepository.updateTableStatus(companyId, tableId, status);
    }

    public Tables occupyTable(String companyId, String tableId) {
        return updateTableStatusAndReturn(companyId, tableId, "Occupied");
    }

    public Tables reserveTable(String companyId, String tableId) {
        return updateTableStatusAndReturn(companyId, tableId, "Reserved");
    }

    public Tables freeTable(String companyId, String tableId) {
        return updateTableStatusAndReturn(companyId, tableId, "Available");
    }

    public Tables markTableForMaintenance(String companyId, String tableId) {
        return updateTableStatusAndReturn(companyId, tableId, "Maintenance");
    }

    private Tables updateTableStatusAndReturn(String companyId, String tableId, String status) {
        if (updateTableStatus(companyId, tableId, status)) {
            return getTableById(companyId, tableId)
                    .orElseThrow(() -> new RuntimeException("Table not found after status update"));
        }
        throw new RuntimeException("Failed to update table status");
    }

    private boolean isValidStatus(String status) {
        return status == null || (!status.equals("Available") &&
                !status.equals("Occupied") &&
                !status.equals("Reserved") &&
                !status.equals("Maintenance"));
    }

    public List<Tables> getTablesForCapacity(String companyId, int numberOfPeople) {
        List<Tables> allTables = getAllTables(companyId);

        return allTables.stream()
                .filter(table ->
                        table.getCapacity() >= numberOfPeople &&
                                table.getStatus().equals("Available")
                )
                .sorted(Comparator.comparingInt(Tables::getCapacity))
                .toList();
    }

    public int getTotalSeatingCapacity(String companyId) {
        List<Tables> allTables = getAllTables(companyId);

        return allTables.stream()
                .mapToInt(Tables::getCapacity)
                .sum();
    }

    public int getAvailableSeatingCapacity(String companyId) {
        List<Tables> availableTables = getAvailableTables(companyId);

        return availableTables.stream()
                .mapToInt(Tables::getCapacity)
                .sum();
    }

    public List<Tables> getLargeTables(String companyId, int minCapacity) {
        return getTablesByCapacityRange(companyId, minCapacity, Integer.MAX_VALUE);
    }

    public List<Tables> getSmallTables(String companyId, int maxCapacity) {
        return getTablesByCapacityRange(companyId, 1, maxCapacity);
    }
}