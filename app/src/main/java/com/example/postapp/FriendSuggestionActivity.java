package com.example.postapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FriendSuggestionActivity extends AppCompatActivity {
    ListView suggestionListView;
    AppCompatButton homeButton;
    FriendSuggestionAdapter adapter;
    List<FriendSuggestion> displayList;
    Account currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_friend_suggestion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        currentUser = AccountStorage.getCurrentAccount();
        if (currentUser == null) {
            Toast.makeText(this, "Lỗi: Vui lòng đăng nhập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        initViews();
        initData();
        handleEvents();
    }

    private void initViews() {
        homeButton = findViewById(R.id.homeButton);
        suggestionListView = findViewById(R.id.suggestionListView);
    }

    private void initData() {
        displayList = new ArrayList<>();
        adapter = new FriendSuggestionAdapter(
                this,
                R.layout.friend_suggestion_item,
                displayList,
                account -> {
                    FriendStorage.addFriend(currentUser.getId(), account.getId());
                    refreshSuggestionList();
                    Toast.makeText(this, "Đã thêm " + account.getName() + " vào bạn bè!", Toast.LENGTH_SHORT).show();
                }
        );
        suggestionListView.setAdapter(adapter);
        refreshSuggestionList();
    }

    private void handleEvents() {
        suggestionListView.setOnItemClickListener((parent, view, position, id) -> {
            FriendSuggestion suggestion = displayList.get(position);
            Intent intent = new Intent(FriendSuggestionActivity.this, ProfileActivity.class);
            intent.putExtra("email", suggestion.getAccount().getEmail());
            startActivity(intent);
        });
        homeButton.setOnClickListener(v -> navigateToPostOrLogin());
    }

    private void navigateToPostOrLogin() {
        Account currentAccount = AccountStorage.getCurrentAccount();
        if (currentAccount == null) {
            Toast.makeText(this, "Lỗi: Vui lòng đăng nhập!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(FriendSuggestionActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        Intent intent = new Intent(FriendSuggestionActivity.this, PostActivity.class);
        intent.putExtra("email", currentAccount.getEmail());
        startActivity(intent);
        finish();
    }

    private void refreshSuggestionList() {
        displayList.clear();
        Set<Integer> contactMatchedIds = addContactSuggestions();
        addOtherSuggestions(contactMatchedIds);
        adapter.notifyDataSetChanged();
    }

    private Set<Integer> addContactSuggestions() {
        Set<Integer> matchedIds = new HashSet<>();
        List<Contact> contacts = ContactStorage.getContactsByOwner(currentUser.getId());
        contacts.sort(Comparator.comparing(Contact::getName));
        for (Contact contact : contacts) {
            Account account = AccountStorage.GetAccount(ContactStorage.normalizeEmail(contact.getEmail()));
            if (account != null && canSuggest(account) && !matchedIds.contains(account.getId())) {
                displayList.add(new FriendSuggestion(account, true));
                matchedIds.add(account.getId());
            }
        }
        return matchedIds;
    }

    private void addOtherSuggestions(Set<Integer> excludedIds) {
        List<Account> accounts = new ArrayList<>(AccountStorage.accountMap.values());
        accounts.sort(Comparator.comparing(Account::getName));
        for (Account account : accounts) {
            if (canSuggest(account) && !excludedIds.contains(account.getId())) {
                displayList.add(new FriendSuggestion(account, false));
            }
        }
    }

    private boolean canSuggest(Account account) {
        return account.getId() != currentUser.getId()
                && !FriendStorage.areFriends(currentUser.getId(), account.getId());
    }
}
