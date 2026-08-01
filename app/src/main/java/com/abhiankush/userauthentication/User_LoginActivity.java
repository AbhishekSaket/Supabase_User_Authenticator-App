package com.abhiankush.userauthentication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class User_LoginActivity extends AppCompatActivity {


    private EditText loginEmailEditText, loginPasswordEditText;
    private Button userloginBtn;
    private TextView createAccoount;
    private ProgressBar loginProgressBar;

    private SupabaseAuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_login);





        // Initialize Views
        loginEmailEditText = findViewById(R.id.loginEmailEditText);
        loginPasswordEditText = findViewById(R.id.loginPasswordEditText);
        userloginBtn = findViewById(R.id.userloginBtn);
        createAccoount = findViewById(R.id.createAccoount);
        loginProgressBar = findViewById(R.id.loginProgressBar);

        // Initialize Supabase API
        authService = ApiClient.getClient().create(SupabaseAuthService.class);

        // Login Button Click
        userloginBtn.setOnClickListener(v -> loginUser());

        // Create Account Click
        createAccoount.setOnClickListener(v -> {
            Intent intent = new Intent(User_LoginActivity.this, User_RegisterActivity.class);
            startActivity(intent);
            finish();
        });


    }

    private void loginUser() {

        String email = loginEmailEditText.getText().toString().trim();
        String password = loginPasswordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            loginEmailEditText.setError("Enter Email");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            loginPasswordEditText.setError("Enter Password");
            return;
        }

        loginProgressBar.setVisibility(View.VISIBLE);

        // Create request body
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);

        // call the method of login user

        Call<JsonObject> call = authService.loginUser(
                SupabaseConfig.SUPABASE_ANON_KEY,
                body
        );

        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                loginProgressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {

                    JsonObject responseBody = response.body();

                    if (responseBody.has("access_token")) {

                        String accessToken = responseBody.get("access_token").getAsString();

                        // Save login session
                        SharedPreferences pref = getSharedPreferences("login", MODE_PRIVATE);
                        SharedPreferences.Editor editor = pref.edit();
                        editor.putBoolean("flag", true);
                        editor.putString("access_token", accessToken);
                        editor.putString("email", email);   // ⭐ IMPORTANT
                        editor.apply();

                        Toast.makeText(User_LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(User_LoginActivity.this, End_Auth.class);
                        startActivity(intent);
                        finish();

                    } else {
                        Toast.makeText(User_LoginActivity.this, "Login Failed", Toast.LENGTH_LONG).show();
                    }

                } else {
                    Toast.makeText(User_LoginActivity.this, "Invalid Email or Password", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                loginProgressBar.setVisibility(View.GONE);
                Toast.makeText(User_LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }


        });
    }
}