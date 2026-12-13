package com.codegnan.app.javalabequipmentsysapp.service;

import com.codegnan.app.javalabequipmentsysapp.entity.User;

// Inheritance: Student extends User
public class Student extends User {

    private String department;

    public Student(int id, String name, String department) {
        super(id, name);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    // Method overriding
    @Override
    public void showProfile() {
        System.out.println("Student Profile");
        System.out.println("ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Department: " + department);
    }
}