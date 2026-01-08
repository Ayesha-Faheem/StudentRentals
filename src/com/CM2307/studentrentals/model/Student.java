package com.CM2307.studentrentals.model;


public final class Student extends User {
    private final String universityName;
    private final String studentId;

    public Student(String name, String email, String password, String universityName, String studentId) {
        super(name, email, password);
        this.universityName = requireNonBlank(universityName, "universityName");
        this.studentId = requireNonBlank(studentId, "studentId");
    }

    public String getUniversityName() { return universityName; }
    public String getStudentId() { return studentId; }
}

