package com.example.postapp;

import java.util.HashMap;

public class AccountStorage {
    private static Account currentAccount;
    public static HashMap<Integer, Account> accountMap = new HashMap<>();
    public static HashMap<String, Integer> emailMap = new HashMap<>();

    public static int generateMEXId() {
        int mex = 0;
        while (accountMap.containsKey(mex)) mex++;
        return mex;
    }

    public static Account getCurrentAccount() {
        return currentAccount;
    }

    public static void setCurrentAccount(Account newCurrentAccount) {
        currentAccount = newCurrentAccount;
    }

    public static boolean CheckExistedAccount(int id) {
        return accountMap.containsKey(id);
    }

    public static boolean CheckExistedAccount(String email) {
        return emailMap.containsKey(ContactStorage.normalizeEmail(email));
    }

    public static void AddAccount(Account newAccount) {
        accountMap.put(newAccount.getId(), newAccount);
        emailMap.put(ContactStorage.normalizeEmail(newAccount.getEmail()), newAccount.getId());
    }

    public static void RemoveAccount(String email) {
        String normalizedEmail = ContactStorage.normalizeEmail(email);
        if (emailMap.containsKey(normalizedEmail)) {
            int id = emailMap.get(normalizedEmail);
            accountMap.remove(id);
            emailMap.remove(normalizedEmail);
        }
    }

    public static Account GetAccount(String email) {
        if (CheckExistedAccount(email)) {
            int id = emailMap.get(ContactStorage.normalizeEmail(email));
            return accountMap.get(id);
        }
        return null;
    }

    public static boolean CheckCorrectPassword(String email, String password) {
        Account acc = GetAccount(email);
        if (acc != null) {
            return acc.getPassword().equals(password);
        }
        return false;
    }

    public static boolean UpdateEmail(String oldEmail, String newEmail) {
        String normalizedOldEmail = ContactStorage.normalizeEmail(oldEmail);
        String normalizedNewEmail = ContactStorage.normalizeEmail(newEmail);
        if (!CheckExistedAccount(normalizedOldEmail) || CheckExistedAccount(normalizedNewEmail)) {
            return false;
        }
        int currentId = emailMap.get(normalizedOldEmail);
        Account account = accountMap.get(currentId);
        account.setEmail(newEmail);
        emailMap.remove(normalizedOldEmail);
        emailMap.put(normalizedNewEmail, currentId);
        return true;
    }
}
