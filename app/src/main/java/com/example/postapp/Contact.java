package com.example.postapp;

public class Contact {
    private final int id;
    private final int ownerId;
    private String name;
    private String email;

    Contact(int ownerId, String name, String email) {
        this.id = ContactStorage.generateMEXId();
        this.ownerId = ownerId;
        this.name = name;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
