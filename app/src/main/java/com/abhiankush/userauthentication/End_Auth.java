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

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class End_Auth extends AppCompatActivity {

    private Button logoutBtn,  letsStartBtn;
    private TextView welcomeText;

    private SupabaseAuthService authService;

    private  String  name, dob, age, blood, height, weight, gender,address, occupation, marital ;
    private String email1, username;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔒 AUTO LOGIN CHECK (VERY IMPORTANT)
//
//        SharedPreferences pref = getSharedPreferences("login", MODE_PRIVATE);
//        boolean isLoggedIn = pref.getBoolean("flag", false);
//
//        if (!isLoggedIn) {
//
//            Intent intent = new Intent(End_Auth.this, LoginActivity.class);
//            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//            startActivity(intent);
//            finish();
//            return;
//        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_end_auth);

        logoutBtn = findViewById(R.id.logoutBtn);
        welcomeText = findViewById(R.id.welcomeText);
        letsStartBtn = findViewById(R.id.letsStartBtn);


        authService = ApiClient.getClient().create(SupabaseAuthService.class);

        fetchUserData();



// call the logout method when logOut button is clicked
//        logoutBtn.setOnClickListener(v -> logoutUser());




        letsStartBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent newIntent  = new Intent(End_Auth.this, AppFirstPage.class);
                startActivity(newIntent);

                SharedPreferences sharedPreferences = getSharedPreferences("Supabase_userData", MODE_PRIVATE);

                // add supabase data to shared preferences

                // if condition is used to check if the supabase connect before adding data to shared preferences    (manly for offline use)

                if (name != null && email1 != null) {

                    SharedPreferences.Editor supabase_editor = sharedPreferences.edit();

                    supabase_editor.putString("supabase_email", email1);
                    supabase_editor.putString("supabase_username", username);


                    supabase_editor.putString("supabase_name", name);
                    supabase_editor.putString("supabase_dob", dob);
                    supabase_editor.putString("supabase_age", age);
                    supabase_editor.putString("supabase_blood", blood);
                    supabase_editor.putString("supabase_height", height);
                    supabase_editor.putString("supabase_weight", weight);
                    supabase_editor.putString("supabase_gender", gender);
                    supabase_editor.putString("supabase_address", address);
                    supabase_editor.putString("supabase_occupation", occupation);
                    supabase_editor.putString("supabase_marital", marital);


                    supabase_editor.apply();
//                supabase_editor.commit();                  // or


                }


            }
        });
    }

    private void fetchUserData() {

        SharedPreferences pref = getSharedPreferences("login", MODE_PRIVATE);

        String accessToken = pref.getString("access_token", null);
        String email = pref.getString("email", null);

        if (accessToken == null || email == null) return;

        Call<JsonArray> call =
                authService.getUserByEmail(
                        "Bearer " + accessToken,
                        SupabaseConfig.SUPABASE_ANON_KEY,
                        "eq." + email
                );

        call.enqueue(new Callback<JsonArray>() {

            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {

                if (response.isSuccessful() &&
                        response.body() != null &&
                        response.body().size() > 0) {

                    JsonObject user = response.body().get(0).getAsJsonObject();

                    email1 = user.get("email").getAsString();
                    username = user.get("username").getAsString();

                    name = user.get("full_name").getAsString();
                    dob = user.get("dob").getAsString();
                    age = user.get("age").getAsString();
                    blood = user.get("blood_group").getAsString();
                    height = user.get("height").getAsString();
                    weight = user.get("weight").getAsString();
                    gender = user.get("gender").getAsString();
                    address = user.get("address").getAsString();
                    occupation = user.get("occupation").getAsString();
                    marital = user.get("marital_status").getAsString();


                    welcomeText.setText(

                            "Hello! " + name
//                            "Hello! " + name +
//                                    "\nGender: " + gender + "\nDOB: " + dob + "\nAge: " + age + "\nBlood Group: " + blood +
//                                    "\nHeight: " + height + " cm" + "\nWeight: " + weight + " kg" + "\nAddress: " + address +
//                                    "\nOccupation: " + occupation + "\nMarital Status: " + marital +
//
//                                    "\nEmail: " + email1 + "\nUsername: " + username

                    );

                } else {

                    Toast.makeText(End_Auth.this,
                            "User data not found",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {

                Toast.makeText(End_Auth.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }



    //  logout method   that called on logOut Button click

//    private void logoutUser() {
//
//        SharedPreferences.Editor editor =
//                getSharedPreferences("login", MODE_PRIVATE).edit();
//
//        editor.clear();
//        editor.apply();
//
//        Toast.makeText(this,
//                "Logged Out Successfully",
//                Toast.LENGTH_SHORT).show();
//
//        Intent intent =
//                new Intent(End_Auth.this, LoginActivity.class);
//
//        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
//                Intent.FLAG_ACTIVITY_CLEAR_TASK);
//
//        startActivity(intent);
//        finish();
//    }
}