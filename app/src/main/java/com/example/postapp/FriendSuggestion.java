package com.example.postapp;

public class FriendSuggestion {
    private final Account account;
    private final boolean fromContact;

    FriendSuggestion(Account account, boolean fromContact) {
        this.account = account;
        this.fromContact = fromContact;
    }

    public Account getAccount() {
        return account;
    }

    public boolean isFromContact() {
        return fromContact;
    }
}
