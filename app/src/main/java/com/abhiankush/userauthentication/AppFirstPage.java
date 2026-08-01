package com.abhiankush.userauthentication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AppFirstPage extends AppCompatActivity {

    TextView profileDetailText;

    Button userlogoutBtn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔒 AUTO LOGIN CHECK (VERY IMPORTANT)

        SharedPreferences pref = getSharedPreferences("login", MODE_PRIVATE);
        boolean isLoggedIn = pref.getBoolean("flag", false);

        if (!isLoggedIn) {

            Intent intent = new Intent(AppFirstPage.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }


        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_app_first_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        profileDetailText = findViewById(R.id.profileDetailText);
        userlogoutBtn = findViewById(R.id.userlogoutBtn);

        // call logout function
        userlogoutBtn.setOnClickListener(v -> logoutUser());




        SharedPreferences sharedPreferences = getSharedPreferences("Supabase_userData", MODE_PRIVATE);

        String supabase_name = sharedPreferences.getString("supabase_name", "");
        String supabase_email = sharedPreferences.getString("supabase_email", "");
        String supabase_username = sharedPreferences.getString("supabase_username", "");
        String supabase_dob = sharedPreferences.getString("supabase_dob", "");


        profileDetailText.setText("Hello! " + supabase_name +
                "\nEmail: " + supabase_email +
                "\nDOB: " + supabase_dob +
                "\nUsername: " + supabase_username );



    }


    private void logoutUser() {

        SharedPreferences.Editor editor =
                getSharedPreferences("login", MODE_PRIVATE).edit();

        editor.clear();
        editor.apply();

        Toast.makeText(this,
                "Logged Out Successfully",
                Toast.LENGTH_SHORT).show();

        Intent intent =
                new Intent(AppFirstPage.this, LoginActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }


}