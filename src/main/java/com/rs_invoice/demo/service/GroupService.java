package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.Group;
import com.rs_invoice.demo.repository.GroupImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class GroupService {

    @Autowired
    private GroupImpl groupRepository;

    public Group createGroup(String companyId, Group group) {
        // Validate group code uniqueness
        Optional<Group> existingGroup = groupRepository
                .findGroupByCodeOnCompany(companyId, group.getCode());

        if (existingGroup.isPresent()) {
            throw new RuntimeException("Group with code " + group.getCode() + " already exists");
        }

        // Set default values
        if (group.getDisplayOrder() == 0) {
            // Get next display order
            List<Group> allGroups = groupRepository.findAllByCompanyId(companyId);
            int maxOrder = allGroups.stream()
                    .mapToInt(Group::getDisplayOrder)
                    .max()
                    .orElse(0);
            group.setDisplayOrder(maxOrder + 1);
        }

        if (group.getDescription() == null) {
            group.setDescription("");
        }

        if (group.getKotPrinter() == null) {
            group.setKotPrinter("DEFAULT");
        }

        if (!group.isActive()) {
            group.setActive(true); // Default to active
        }

        return groupRepository.createGroup(companyId, group);
    }

    public List<Group> getAllGroups(String companyId) {
        List<Group> groups = groupRepository.findAllByCompanyId(companyId);
        // Sort by display order, then name
        return groups.stream()
                .sorted(Comparator
                        .comparing(Group::getDisplayOrder)
                        .thenComparing(Group::getName))
                .toList();
    }

    public Optional<Group> getGroupById(String companyId, String groupId) {
        return groupRepository.findGroupByIdOnCompany(companyId, groupId);
    }

    public Optional<Group> getGroupByCode(String companyId, String code) {
        return groupRepository.findGroupByCodeOnCompany(companyId, code);
    }

    public Group updateGroup(String companyId, String groupId, Group updatedGroup) {
        // Check if group exists
        getGroupById(companyId, groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + groupId));

        // Check if new code conflicts with other groups
        Optional<Group> existingWithSameCode = groupRepository
                .findGroupByCodeOnCompany(companyId, updatedGroup.getCode());

        if (existingWithSameCode.isPresent() &&
                !existingWithSameCode.get().getId().equals(groupId)) {
            throw new RuntimeException("Another group already has code: " + updatedGroup.getCode());
        }

        return groupRepository.updateGroup(companyId, groupId, updatedGroup);
    }

    public boolean deleteGroup(String companyId, String groupId) {
        // Check if group has any products associated (you might want to add this check)
        return groupRepository.deleteGroup(companyId, groupId);
    }

    public void importGroups(String companyId, List<Group> groups) {
        // Validate all group codes are unique in the batch
        long uniqueCodes = groups.stream()
                .map(Group::getCode)
                .distinct()
                .count();

        if (uniqueCodes != groups.size()) {
            throw new RuntimeException("Duplicate group codes found in import batch");
        }

        // Check for conflicts with existing groups
        for (Group group : groups) {
            Optional<Group> existing = groupRepository
                    .findGroupByCodeOnCompany(companyId, group.getCode());

            if (existing.isPresent()) {
                throw new RuntimeException(
                        "Group with code " + group.getCode() + " already exists"
                );
            }
        }

        groupRepository.bulkInsert(companyId, groups);
    }

    public List<Group> searchGroups(String companyId, String searchTerm) {
        List<Group> allGroups = getAllGroups(companyId);

        return allGroups.stream()
                .filter(group ->
                        group.getCode().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                group.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                (group.getDescription() != null &&
                                        group.getDescription().toLowerCase().contains(searchTerm.toLowerCase()))
                )
                .toList();
    }

    public List<Group> getActiveGroups(String companyId) {
        return groupRepository.findActiveGroupsByCompanyId(companyId);
    }

    public boolean toggleGroupActiveStatus(String companyId, String groupId, boolean active) {
        return groupRepository.toggleGroupStatus(companyId, groupId, active);
    }

    public List<Group> getGroupsByKotPrinter(String companyId, String kotPrinter) {
        return groupRepository.findGroupsByKotPrinter(companyId, kotPrinter);
    }

    public void reorderGroups(String companyId, List<String> groupIdsInOrder) {
        List<Group> allGroups = getAllGroups(companyId);

        for (int i = 0; i < groupIdsInOrder.size(); i++) {
            String groupId = groupIdsInOrder.get(i);
            for (Group group : allGroups) {
                if (group.getId().equals(groupId)) {
                    if (group.getDisplayOrder() != (i + 1)) {
                        group.setDisplayOrder(i + 1);
                        groupRepository.updateGroup(companyId, groupId, group);
                    }
                    break;
                }
            }
        }
    }
}