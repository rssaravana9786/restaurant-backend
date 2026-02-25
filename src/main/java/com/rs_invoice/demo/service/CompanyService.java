package com.rs_invoice.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import com.rs_invoice.demo.model.Branch;
import com.rs_invoice.demo.model.Company;

@Service
public class CompanyService {
    @Autowired
    private MongoTemplate mongoTemplate;

    public Company
    updateCompanyBasic(String companyId, Company updatedCompany) {
        Company existingCompany = mongoTemplate.findById(companyId, Company.class);
        if (existingCompany != null) {
            existingCompany.setName(updatedCompany.getName());
            existingCompany.setAddress(updatedCompany.getAddress());
            existingCompany.setPhone(updatedCompany.getPhone());
            existingCompany.setEmail(updatedCompany.getEmail());
            existingCompany.setGstin(updatedCompany.getGstin());
            existingCompany.setPan(updatedCompany.getPan());
            existingCompany.setLogo(updatedCompany.getLogo());
            return mongoTemplate.save(existingCompany);
        }
        throw new RuntimeException("Company not found");

    }

    public void addBranch(String companyId, Branch newBranch) {
        Company existingCompany = mongoTemplate.findById(companyId, Company.class);
        if (existingCompany != null) {
            existingCompany.getBranches().add(newBranch);
            mongoTemplate.save(existingCompany);
        }
    }

    public Branch updateBranch(String companyId, String branchId, Branch updatedBranch) {
        Company existingCompany = mongoTemplate.findById(companyId, Company.class);
        if (existingCompany != null) {
            for (Branch branch : existingCompany.getBranches()) {
                if (branch.getId().equals(branchId)) {
                    branch.setName(updatedBranch.getName());
                    branch.setAddress(updatedBranch.getAddress());
                    branch.setPhone(updatedBranch.getPhone());
                    branch.setEmail(updatedBranch.getEmail());
                    mongoTemplate.save(existingCompany);
                    return branch;
                }
            }
        }
         throw new RuntimeException("Branch not found");
    }
}
