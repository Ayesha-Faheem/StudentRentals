package com.CM2307.studentrentals.factory;


import com.CM2307.studentrentals.model.Homeowner;
import com.CM2307.studentrentals.model.Student;

public interface UserFactory {
    Student createStudent(String name, String email, String password,
                          String universityName, String studentId);

    Homeowner createHomeowner(String name, String email, String password);
}

