package com.rs_invoice.demo.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.rs_invoice.demo.model.Users;

public interface UserRepo extends MongoRepository<Users,Integer> {

    public Users findByName(String name);
}