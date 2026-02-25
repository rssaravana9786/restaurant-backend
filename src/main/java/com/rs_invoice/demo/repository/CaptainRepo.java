package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.Captain;
import java.util.List;
import java.util.Optional;

public interface CaptainRepo {
    Captain createCaptain(String companyId, Captain captain);
    List<Captain> findAllByCompanyId(String companyId);
    Optional<Captain> findCaptainByNameOnCompany(String companyId, String name);
    Optional<Captain> findCaptainByIdOnCompany(String companyId, String captainId);
    Captain updateCaptain(String companyId, String captainId, Captain updatedCaptain);
    boolean deleteCaptain(String companyId, String captainId);
    void bulkInsert(String companyId, List<Captain> captains);
    Optional<Captain> findCaptainByPhoneOnCompany(String companyId, String phone);
    Optional<Captain> findCaptainByEmailOnCompany(String companyId, String email);
    List<Captain> findCaptainsByCommissionRange(String companyId, double minCommission, double maxCommission);
}