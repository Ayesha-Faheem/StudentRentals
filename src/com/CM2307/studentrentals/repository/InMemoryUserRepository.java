package com.CM2307.studentrentals.repository;


import com.CM2307.studentrentals.model.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> byEmail = new HashMap<>();

    @Override
    public boolean emailExists(String email) {
        if (email == null) return false;
        return byEmail.containsKey(email.toLowerCase());
    }

    @Override
    public void save(User user) {
        byEmail.put(user.getEmail().toLowerCase(), user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return Optional.ofNullable(byEmail.get(email.toLowerCase()));
    }
}

