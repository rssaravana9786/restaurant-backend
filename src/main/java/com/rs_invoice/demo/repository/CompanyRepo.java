package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.Products;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.rs_invoice.demo.model.Company;

import java.util.List;
import java.util.Optional;

public interface CompanyRepo extends MongoRepository<Company, String> {

}
