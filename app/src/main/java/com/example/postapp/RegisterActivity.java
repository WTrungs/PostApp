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

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        var createButton = findViewById(R.id.createButton);
        TextView backToLoginLink = findViewById(R.id.backToLoginLink);
        backToLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
        createButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                EditText nameTextBox = findViewById(R.id.nameTextBox);
                EditText emailTextBox = findViewById(R.id.emailTextBox);
                EditText passwordTextBox = findViewById(R.id.passwordTextBox);
                EditText confirmTextBox = findViewById(R.id.confirmTextBox);
                String name = nameTextBox.getText().toString();
                String email = emailTextBox.getText().toString();
                String password = passwordTextBox.getText().toString();
                String confirm = confirmTextBox.getText().toString();
                if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Lỗi: Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                }
                else if (!confirm.equals(password)) {
                    Toast.makeText(RegisterActivity.this, "Lỗi: Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
                }
                else if (AccountStorage.CheckExistedAccount(email)) {
                    Toast.makeText(RegisterActivity.this, "Lỗi: Tài khoản đã tồn tại!", Toast.LENGTH_SHORT).show();
                }
                else {
                    Account newAccount = new Account(name, email, password);
                    AccountStorage.AddAccount(newAccount);
                    AccountStorage.setCurrentAccount(newAccount);
                    Intent intent = new Intent(RegisterActivity.this, PostActivity.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                    finish();
                }
            }
        });
    }
}
