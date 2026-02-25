package com.rs_invoice.demo.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rs_invoice.demo.model.Users;
import com.rs_invoice.demo.repository.UserRepo;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserRepo userRepo;

    public UserController(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @GetMapping
    List<Users> getAllUsers() {
        return userRepo.findAll();
    }

    @PostMapping
    public Users createUser(@RequestBody Users user) {
        return userRepo.save(user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Users> getUsersById(@PathVariable int id) {
        return userRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{name}")
    public Users getUserByName(@RequestParam String name) {
        return userRepo.findByName(name);
    }

    @PutMapping("/{id}")
    public Users updUsers(@PathVariable int id, @RequestBody Users user) {
        user.setId(id);
        return userRepo.save(user);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable int id) {
        userRepo.deleteById(id);
    }
}
