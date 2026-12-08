package com.studentmgmt.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model (JavaBean) representing a row in the 'students' table.
 */
public class Student {

    private int id;
    private String rollNumber;
    private String fullName;
    private String email;
    private String department;
    private int yearOfStudy;
    private BigDecimal gpa;
    private LocalDateTime createdAt;

    public Student() {
    }

    public Student(String rollNumber, String fullName, String email,
                   String department, int yearOfStudy, BigDecimal gpa) {
        this.rollNumber = rollNumber;
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.yearOfStudy = yearOfStudy;
        this.gpa = gpa;
    }

    public Student(int id, String rollNumber, String fullName, String email,
                   String department, int yearOfStudy, BigDecimal gpa, LocalDateTime createdAt) {
        this(rollNumber, fullName, email, department, yearOfStudy, gpa);
        this.id = id;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(int yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public BigDecimal getGpa() {
        return gpa;
    }

    public void setGpa(BigDecimal gpa) {
        this.gpa = gpa;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
