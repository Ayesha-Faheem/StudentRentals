package com.CM2307.studentrentals.repository;


import com.CM2307.studentrentals.model.User;
import java.util.Optional;

public interface UserRepository {
    boolean emailExists(String email);
    void save(User user);
    Optional<User> findByEmail(String email);
}

