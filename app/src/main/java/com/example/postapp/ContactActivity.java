package com.example.postapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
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
import java.util.List;

public class ContactActivity extends AppCompatActivity {
    EditText contactNameTextBox, contactEmailTextBox;
    AppCompatButton addContactButton, homeButton;
    ListView contactListView;
    ContactListAdapter adapter;
    List<Contact> displayList;
    Account currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contact);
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
        contactNameTextBox = findViewById(R.id.contactNameTextBox);
        contactEmailTextBox = findViewById(R.id.contactEmailTextBox);
        addContactButton = findViewById(R.id.addContactButton);
        homeButton = findViewById(R.id.homeButton);
        contactListView = findViewById(R.id.contactListView);
    }

    private void initData() {
        displayList = new ArrayList<>();
        adapter = new ContactListAdapter(this, R.layout.contact_item, displayList);
        contactListView.setAdapter(adapter);
        refreshContactList();
    }

    private void handleEvents() {
        addContactButton.setOnClickListener(v -> {
            String name = contactNameTextBox.getText().toString().trim();
            String email = ContactStorage.normalizeEmail(contactEmailTextBox.getText().toString());
            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên và email!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (ContactStorage.hasContactEmail(currentUser.getId(), email)) {
                Toast.makeText(this, "Email này đã có trong danh bạ!", Toast.LENGTH_SHORT).show();
                return;
            }
            ContactStorage.addContact(new Contact(currentUser.getId(), name, email));
            contactNameTextBox.setText("");
            contactEmailTextBox.setText("");
            refreshContactList();
            Toast.makeText(this, "Đã thêm vào danh bạ!", Toast.LENGTH_SHORT).show();
        });
        homeButton.setOnClickListener(v -> navigateToPostOrLogin());
        contactListView.setOnItemClickListener((parent, view, position, id) -> {
            Contact contact = displayList.get(position);
            Account account = AccountStorage.GetAccount(contact.getEmail());
            if (account == null) {
                Toast.makeText(this, "Liên hệ này chưa có tài khoản trong hệ thống!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(ContactActivity.this, ProfileActivity.class);
            intent.putExtra("email", account.getEmail());
            startActivity(intent);
        });
    }

    private void navigateToPostOrLogin() {
        Account currentAccount = AccountStorage.getCurrentAccount();
        if (currentAccount == null) {
            Toast.makeText(this, "Lỗi: Vui lòng đăng nhập!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ContactActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        Intent intent = new Intent(ContactActivity.this, PostActivity.class);
        intent.putExtra("email", currentAccount.getEmail());
        startActivity(intent);
        finish();
    }

    private void refreshContactList() {
        displayList.clear();
        displayList.addAll(ContactStorage.getContactsByOwner(currentUser.getId()));
        displayList.sort(Comparator.comparing(Contact::getName));
        adapter.notifyDataSetChanged();
    }
}
