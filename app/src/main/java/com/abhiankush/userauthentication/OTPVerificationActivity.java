package com.abhiankush.userauthentication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OTPVerificationActivity extends AppCompatActivity {

    TextView userEmailDisplay, resendOtpText;
    EditText otpEditText;
    Button verifyOtpButton;
    ProgressBar progressBar;

    String email, name, password;
    String accessToken;

    // profile data
    String fullName, dob, age, gender, blood;
    String height, weight, address, occupation, marital;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_otpverification);

        userEmailDisplay = findViewById(R.id.userEmailDisplay);
        otpEditText = findViewById(R.id.otpEditText);
        verifyOtpButton = findViewById(R.id.verifyOtpButton);
        resendOtpText = findViewById(R.id.resendOtpText);
        progressBar = findViewById(R.id.progressBar);

        // get basic info
        email = getIntent().getStringExtra("email");
        name = getIntent().getStringExtra("username");
        password = getIntent().getStringExtra("password");

        // get popup profile info
        fullName = getIntent().getStringExtra("fullName");
        dob = getIntent().getStringExtra("dob");
        age = getIntent().getStringExtra("age");
        gender = getIntent().getStringExtra("gender");
        blood = getIntent().getStringExtra("blood");
        height = getIntent().getStringExtra("height");
        weight = getIntent().getStringExtra("weight");
        address = getIntent().getStringExtra("address");
        occupation = getIntent().getStringExtra("occupation");
        marital = getIntent().getStringExtra("marital");

        userEmailDisplay.setText(email);

        verifyOtpButton.setOnClickListener(v -> verifyOTP());
        resendOtpText.setOnClickListener(v -> resendOTP());
    }

    // ================= VERIFY OTP =================

    private void verifyOTP() {

        String otp = otpEditText.getText().toString().trim();

        if (otp.length() != 6) {
            otpEditText.setError("Enter 6 digit OTP");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("token", otp);
        body.put("type", "email");

        SupabaseAuthService service =
                ApiClient.getClient().create(SupabaseAuthService.class);

        Call<ResponseBody> call =
                service.verifyOtp(SupabaseConfig.SUPABASE_ANON_KEY, body);

        call.enqueue(new Callback<ResponseBody>() {

            @Override
            public void onResponse(Call<ResponseBody> call,
                                   Response<ResponseBody> response) {

                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {

                    try {

                        String responseString = response.body().string();
                        JSONObject jsonObject = new JSONObject(responseString);

                        accessToken = jsonObject.getString("access_token");

                        setPassword();

                    } catch (Exception e) {

                        Toast.makeText(OTPVerificationActivity.this,
                                "Parsing error",
                                Toast.LENGTH_SHORT).show();
                    }

                } else {

                    Toast.makeText(OTPVerificationActivity.this,
                            "Invalid or Expired OTP",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {

                progressBar.setVisibility(View.GONE);

                Toast.makeText(OTPVerificationActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    // ================= SET PASSWORD =================

    private void setPassword() {

        Map<String, String> body = new HashMap<>();
        body.put("password", password);

        SupabaseAuthService service =
                ApiClient.getClient().create(SupabaseAuthService.class);

        Call<ResponseBody> call =
                service.setPassword(
                        SupabaseConfig.SUPABASE_ANON_KEY,
                        "Bearer " + accessToken,
                        body
                );

        call.enqueue(new Callback<ResponseBody>() {

            @Override
            public void onResponse(Call<ResponseBody> call,
                                   Response<ResponseBody> response) {

                if (response.isSuccessful()) {
                    insertUserData();
                } else {
                    Toast.makeText(OTPVerificationActivity.this,
                            "Password setup failed",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {

                Toast.makeText(OTPVerificationActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    // ================= INSERT USER PROFILE =================

    private void insertUserData() {

        Map<String, Object> body = new HashMap<>();

        body.put("email", email);
        body.put("username", name);
        body.put("full_name", fullName);
        body.put("dob", dob);
        body.put("age", age);
        body.put("gender", gender);
        body.put("blood_group", blood);
        body.put("height", height);
        body.put("weight", weight);
        body.put("address", address);
        body.put("occupation", occupation);
        body.put("marital_status", marital);

        SupabaseAuthService service =
                ApiClient.getClient().create(SupabaseAuthService.class);

        Call<ResponseBody> call =
                service.insertUserData(
                        SupabaseConfig.SUPABASE_ANON_KEY,
                        "Bearer " + accessToken,
                        body
                );

        call.enqueue(new Callback<ResponseBody>() {

            @Override
            public void onResponse(Call<ResponseBody> call,
                                   Response<ResponseBody> response) {

                if (response.isSuccessful()) {

                    SharedPreferences pref =
                            getSharedPreferences("login", MODE_PRIVATE);

                    SharedPreferences.Editor editor = pref.edit();
                    editor.putBoolean("flag", true);
                    editor.putString("access_token", accessToken);
                    editor.putString("email", email);
                    editor.apply();

                    startActivity(new Intent(
                            OTPVerificationActivity.this,
                            End_Auth.class));

                    finish();

                } else {

                    Toast.makeText(OTPVerificationActivity.this,
                            "Database insert failed",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {

                Toast.makeText(OTPVerificationActivity.this,
                        "Insert Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    // ================= RESEND OTP =================

    private void resendOTP() {

        progressBar.setVisibility(View.VISIBLE);

        Map<String, Object> body = new HashMap<>();
        body.put("email", email);

        SupabaseAuthService service =
                ApiClient.getClient().create(SupabaseAuthService.class);

        Call<ResponseBody> call =
                service.sendOtp(
                        SupabaseConfig.SUPABASE_ANON_KEY,
                        body
                );

        call.enqueue(new Callback<ResponseBody>() {

            @Override
            public void onResponse(Call<ResponseBody> call,
                                   Response<ResponseBody> response) {

                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful()) {
                    Toast.makeText(OTPVerificationActivity.this,
                            "OTP Resent Successfully",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(OTPVerificationActivity.this,
                            "Failed to resend OTP",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {

                progressBar.setVisibility(View.GONE);

                Toast.makeText(OTPVerificationActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}