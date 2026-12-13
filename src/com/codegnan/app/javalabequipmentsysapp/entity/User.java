package com.codegnan.app.javalabequipmentsysapp.entity;

// Abstract class: cannot create a User object directly
public abstract class User {

    // Private fields (encapsulation)
    private int id;
    private String name;

    public User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // Every child class must write its own version
    public abstract void showProfile();
}