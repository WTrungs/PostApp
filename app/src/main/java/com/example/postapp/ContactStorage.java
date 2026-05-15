package com.example.postapp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ContactStorage {
    public static HashMap<Integer, Contact> contactMap = new HashMap<>();

    public static int generateMEXId() {
        int mex = 0;
        while (contactMap.containsKey(mex)) {
            mex++;
        }
        return mex;
    }

    public static void addContact(Contact contact) {
        contactMap.put(contact.getId(), contact);
    }

    public static List<Contact> getContactsByOwner(int ownerId) {
        List<Contact> contacts = new ArrayList<>();
        for (Contact contact : contactMap.values()) {
            if (contact.getOwnerId() == ownerId) {
                contacts.add(contact);
            }
        }
        return contacts;
    }

    public static boolean hasContactEmail(int ownerId, String email) {
        String normalizedEmail = normalizeEmail(email);
        for (Contact contact : contactMap.values()) {
            if (contact.getOwnerId() == ownerId
                    && normalizeEmail(contact.getEmail()).equals(normalizedEmail)) {
                return true;
            }
        }
        return false;
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().toLowerCase();
    }
}
