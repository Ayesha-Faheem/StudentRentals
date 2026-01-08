package com.CM2307.studentrentals.service;


import com.CM2307.studentrentals.factory.UserFactory;
import com.CM2307.studentrentals.model.Homeowner;
import com.CM2307.studentrentals.model.Student;
import com.CM2307.studentrentals.repository.UserRepository;

import java.util.Objects;

public final class RegistrationService {
    private final UserRepository users;
    private final UserFactory userFactory;

    public RegistrationService(UserRepository users, UserFactory userFactory) {
        this.users = Objects.requireNonNull(users);
        this.userFactory = Objects.requireNonNull(userFactory);
    }

    public Homeowner registerHomeowner(String name, String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        ensureEmailUnique(normalizedEmail);

        Homeowner h = userFactory.createHomeowner(name, normalizedEmail, password);
        users.save(h);
        return h;
    }

    public Student registerStudent(String name, String email, String password,
                                   String universityName, String studentId) {
        String normalizedEmail = normalizeEmail(email);
        ensureEmailUnique(normalizedEmail);

        Student s = userFactory.createStudent(name, normalizedEmail, password, universityName, studentId);
        users.save(s);
        return s;
    }

    private void ensureEmailUnique(String email) {
        if (users.emailExists(email)) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }
    }

    private String normalizeEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("email cannot be blank");
        }
        return email.trim().toLowerCase();
    }
}

