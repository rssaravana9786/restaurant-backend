package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.Group;
import java.util.List;
import java.util.Optional;

public interface GroupRepo {
    Group createGroup(String companyId, Group group);
    List<Group> findAllByCompanyId(String companyId);
    Optional<Group> findGroupByCodeOnCompany(String companyId, String code);
    Optional<Group> findGroupByIdOnCompany(String companyId, String groupId);
    Group updateGroup(String companyId, String groupId, Group updatedGroup);
    boolean deleteGroup(String companyId, String groupId);
    void bulkInsert(String companyId, List<Group> groups);
    List<Group> findActiveGroupsByCompanyId(String companyId);
    boolean toggleGroupStatus(String companyId, String groupId, boolean active);
}