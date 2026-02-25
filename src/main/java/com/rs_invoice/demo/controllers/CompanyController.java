package com.rs_invoice.demo.controllers;

import java.util.List;
import java.util.Optional;

import com.rs_invoice.demo.model.Products;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.rs_invoice.demo.model.Branch;
import com.rs_invoice.demo.model.Company;
import com.rs_invoice.demo.repository.CompanyRepo;
import com.rs_invoice.demo.service.CompanyService;


@RestController
@RequestMapping("/company")

public class CompanyController {
    @Autowired
    private final CompanyService companyService;

    @Autowired
    private final CompanyRepo companyRepo;

    public CompanyController(CompanyRepo companyRepo, CompanyService companyService) {
        this.companyRepo = companyRepo;
        this.companyService = companyService;
    }
    @GetMapping("/{id}")
    public List<Company> findAll(@PathVariable String id) {
        return companyRepo.findAll();
    }

    @PostMapping
    public Company createCompany(@RequestBody Company company) {        
        return companyRepo.save(company);
    }
        
    @PatchMapping("/updateBasic/{companyId}")
    public Company updateCompanyBasic(@PathVariable String companyId, @RequestBody Company updatedCompany) {
        return companyService.updateCompanyBasic(companyId, updatedCompany);
    }

    @PostMapping("/{id}/addBranch")
    public void addBranch(@RequestParam String id, @RequestBody Branch branch) {
        companyService.addBranch(id, branch);
    }
    
    @PutMapping("/{id}/branch/{id}")
    public Branch updateBranch(@RequestParam String companyId,String branchId,Branch branch){
        return companyService.updateBranch(companyId, branchId, branch);
    }
}
