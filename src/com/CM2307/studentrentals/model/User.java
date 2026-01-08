package com.CM2307.studentrentals.model;

import java.util.UUID;

public abstract class User {
    private final String id;
    private String name;
    private final String email;

    //  storing plain password not hashing it 
    private final String password;

    protected User(String name, String email, String password) {
        this.id = UUID.randomUUID().toString();
        this.name = requireNonBlank(name, "name");
        this.email = requireNonBlank(email, "email").toLowerCase();
        this.password = requireNonBlank(password, "password");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; } // prototype only

    public void setName(String name) {
        this.name = requireNonBlank(name, "name");
    }

    protected static String requireNonBlank(String s, String field) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }
        return s.trim();
    }
}

