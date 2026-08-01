package com.abhiankush.userauthentication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    Button loginBtn, guest_login, signupBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔒 AUTO LOGIN CHECK (VERY IMPORTANT)
        SharedPreferences pref = getSharedPreferences("login", MODE_PRIVATE);
        boolean isLoggedIn = pref.getBoolean("flag", false);

        if (isLoggedIn) {
            Intent intent = new Intent(LoginActivity.this, AppFirstPage.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return; // stop execution
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        loginBtn = findViewById(R.id.loginBtn);
        guest_login = findViewById(R.id.guest_login);
        signupBtn = findViewById(R.id.signupBtn);

        // Guest Login
        guest_login.setOnClickListener(v -> {

            SharedPreferences.Editor editor =
                    getSharedPreferences("login", MODE_PRIVATE).edit();

            editor.putBoolean("flag", true);
            editor.putString("access_token", "guest_user");
            editor.apply();

            Intent intent = new Intent(LoginActivity.this, End_Auth.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Go to Email Login
        loginBtn.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, User_LoginActivity.class);
            startActivity(intent);

        });

        // Go to Register
        signupBtn.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, User_RegisterActivity.class);
            startActivity(intent);

        });
    }
}