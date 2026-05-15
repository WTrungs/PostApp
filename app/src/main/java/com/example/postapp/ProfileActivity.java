package com.example.postapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ProfileActivity extends AppCompatActivity {
    String email;
    Account account;
    TextView profileTitle;
    EditText nameTextBox, emailTextBox, addressTextBox, avatarUrlTextBox, descTextBox;
    AppCompatButton logoutButton, saveButton, homeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        email = getIntent().getStringExtra("email");
        account = AccountStorage.GetAccount(email);
        initViews();
        if (account == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy tài khoản!", Toast.LENGTH_SHORT).show();
            navigateToPostOrLogin();
            return;
        }
        fillData();
        saveButton.setOnClickListener(v -> handleSave());
        logoutButton.setOnClickListener(v -> {
            AccountStorage.setCurrentAccount(null);
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
        homeButton.setOnClickListener(v -> navigateToPostOrLogin());
    }

    private void initViews() {
        profileTitle = findViewById(R.id.profileTitle);
        nameTextBox = findViewById(R.id.nameTextBox);
        emailTextBox = findViewById(R.id.emailTextBox);
        addressTextBox = findViewById(R.id.addressTextBox);
        avatarUrlTextBox = findViewById(R.id.avatarUrlTextBox);
        descTextBox = findViewById(R.id.descTextBox);
        logoutButton = findViewById(R.id.logoutButton);
        saveButton = findViewById(R.id.saveButton);
        homeButton = findViewById(R.id.homeButton);
    }

    private void fillData() {
        profileTitle.setText(account.getName() + "!");
        nameTextBox.setText(account.getName());
        emailTextBox.setText(account.getEmail());
        addressTextBox.setText(account.getAddress());
        avatarUrlTextBox.setText(account.getAvatarUrl());
        descTextBox.setText(account.getDescription());
        Account currentAccount = AccountStorage.getCurrentAccount();
        if (currentAccount == null) {
            navigateToPostOrLogin();
            return;
        }
        if (!ContactStorage.normalizeEmail(currentAccount.getEmail()).equals(ContactStorage.normalizeEmail(email))) {
            disableProfile();
        }
    }

    private void disableProfile() {
        nameTextBox.setEnabled(false);
        emailTextBox.setEnabled(false);
        addressTextBox.setEnabled(false);
        avatarUrlTextBox.setEnabled(false);
        descTextBox.setEnabled(false);
        saveButton.setEnabled(false);
        saveButton.setVisibility(View.GONE);
        logoutButton.setVisibility(View.GONE);
    }

    private void navigateToPostOrLogin() {
        Account currentAccount = AccountStorage.getCurrentAccount();
        if (currentAccount == null) {
            Toast.makeText(this, "Lỗi: Vui lòng đăng nhập!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        Intent intent = new Intent(ProfileActivity.this, PostActivity.class);
        intent.putExtra("email", currentAccount.getEmail());
        startActivity(intent);
        finish();
    }

    private void handleSave() {
        String newName = nameTextBox.getText().toString().trim();
        String newEmail = emailTextBox.getText().toString().trim();
        String address = addressTextBox.getText().toString().trim();
        String avatarUrl = avatarUrlTextBox.getText().toString().trim();
        String desc = descTextBox.getText().toString().trim();
        if (newName.isEmpty() || newEmail.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên và email!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!email.equals(newEmail)) {
            if (AccountStorage.CheckExistedAccount(newEmail)) {
                Toast.makeText(this, "Email này đã được sử dụng bởi tài khoản khác!", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean isUpdated = AccountStorage.UpdateEmail(email, newEmail);
            if (isUpdated) {
                email = newEmail;
            }
        }
        account.setName(newName);
        account.updateExtraData(address, avatarUrl, desc);
        profileTitle.setText(newName + "!");
        PostStorage.updateAuthorName(account.getId(), newName);
        Toast.makeText(this, "Cập nhật thông tin thành công!", Toast.LENGTH_SHORT).show();
    }
}
