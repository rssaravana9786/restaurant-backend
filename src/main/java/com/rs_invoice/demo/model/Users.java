package com.rs_invoice.demo.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public class Users {
    @Id
    int id;
    String name;
    String fullName;
    String password;
    UserRights rights;

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public String getFullName() {
        return fullName;
    }

    public void setName(String name){
        this.name = name;
    }
    public void setRights(UserRights rights) {
        this.rights = rights;
    }
    public UserRights getRights() {
        return rights;
    }
    public void setId(int id) {
        this.id = id;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getName() {
        return name;
    }
    public int getId() {
        return id;
    }
    public String getPassword() {
        return password;
    }
}
