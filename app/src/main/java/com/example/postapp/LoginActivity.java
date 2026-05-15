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

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        TextView registerLink = findViewById(R.id.registerLink);
        TextView forgotLink = findViewById(R.id.forgotLink);
        AppCompatButton signinButton = findViewById(R.id.signinButton);
        registerLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
                finish();
            }
        });
        forgotLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this, "Lỗi: Xin lỗi, tính năng này vẫn chưa được hỗ trợ", Toast.LENGTH_SHORT).show();
            }
        });
        signinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText emailTextBox = findViewById(R.id.emailTextBox);
                EditText passwordTextBox = findViewById(R.id.passwordTextBox);
                String email = emailTextBox.getText().toString();
                String password = passwordTextBox.getText().toString();
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Lỗi: Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                }
                else if (!AccountStorage.CheckExistedAccount(email)) {
                    Toast.makeText(LoginActivity.this, "Lỗi: Tài khoản này chưa tồn tại!", Toast.LENGTH_SHORT).show();
                }
                else if (!AccountStorage.CheckCorrectPassword(email, password)) {
                    Toast.makeText(LoginActivity.this, "Lỗi: Mật khẩu không chính xác!", Toast.LENGTH_SHORT).show();
                }
                else {
                    AccountStorage.setCurrentAccount(AccountStorage.GetAccount(email));
                    Intent intent = new Intent(LoginActivity.this, PostActivity.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                    finish();
                }
            }
        });
    }
}