package com.CM2307.studentrentals.factory;


import com.CM2307.studentrentals.model.Homeowner;
import com.CM2307.studentrentals.model.Student;

public final class DefaultUserFactory implements UserFactory {

    @Override
    public Student createStudent(String name, String email, String password,
                                 String universityName, String studentId) {
        // Any additional creation rules can go here later
        return new Student(name, email, password, universityName, studentId);
    }

    @Override
    public Homeowner createHomeowner(String name, String email, String password) {
        return new Homeowner(name, email, password);
    }
}
