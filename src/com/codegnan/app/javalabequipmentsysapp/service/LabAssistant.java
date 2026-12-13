package com.codegnan.app.javalabequipmentsysapp.service;

import com.codegnan.app.javalabequipmentsysapp.entity.User;

// Inheritance: LabAssistant extends User
public class LabAssistant extends User {

    // The built-in lab assistant always has ID 0
    public LabAssistant() {
        super(0, "Lab Assistant");
    }

    // Method overriding
    @Override
    public void showProfile() {
        System.out.println("Lab Assistant Profile");
        System.out.println("ID: " + getId());
        System.out.println("Name: " + getName());
    }
}