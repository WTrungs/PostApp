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
        return emailMap.containsKey(email);
    }

    public static void AddAccount(Account newAccount) {
        accountMap.put(newAccount.getId(), newAccount);
        emailMap.put(newAccount.getEmail(), newAccount.getId());
    }

    public static void RemoveAccount(String email) {
        if (emailMap.containsKey(email)) {
            int id = emailMap.get(email);
            accountMap.remove(id);
            emailMap.remove(email);
        }
    }

    public static Account GetAccount(String email) {
        if (CheckExistedAccount(email)) {
            int id = emailMap.get(email);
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
        if (!CheckExistedAccount(oldEmail) || CheckExistedAccount(newEmail)) {
            return false;
        }
        int currentId = emailMap.get(oldEmail);
        Account account = accountMap.get(currentId);
        account.setEmail(newEmail);
        emailMap.remove(oldEmail);
        emailMap.put(newEmail, currentId);
        return true;
    }
}