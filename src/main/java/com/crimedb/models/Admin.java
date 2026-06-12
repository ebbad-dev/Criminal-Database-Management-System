package com.crimedb.models;

/** Inheritance and polymorphism: Admin is a User with broader permissions. */
public class Admin extends User {
    @Override
    public boolean hasPermission(String permission) {
        return true;
    }
}
