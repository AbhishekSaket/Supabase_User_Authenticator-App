package com.abhiankush.userauthentication;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class User_RegisterActivity extends AppCompatActivity {

    Button userRegisterBtn;
    TextView haveAccount, popUptextView, errorEditText;

    EditText emailEditText, usernameEditText, passwordEditText;
    ProgressBar progressBar;

    // profile data
    String fullName, dob, age, gender, blood;
    String height, weight, address, occupation, marital;

    String[] genderList = {"Select Gender","Male","Female","Other"};
    String[] bloodList = {"Select Blood Group","A+","A-","B+","B-","AB+","AB-","O+","O-","Other"};
    String[] occupationList = {"Select Occupation","Student","Working Professional","Homemaker","Retired","Self-Employed","Unemployed","Other"};
    String[] maritalList = {"Select Marital Status","Single","Married","Divorced","Widowed","Separated"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_register);

        userRegisterBtn = findViewById(R.id.userRegisterBtn);
        haveAccount = findViewById(R.id.haveAccount);
        popUptextView = findViewById(R.id.popUptextView);
        errorEditText = findViewById(R.id.errorEditText);


        emailEditText = findViewById(R.id.emailEditText);
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        progressBar = findViewById(R.id.progressBar);

        popUptextView.setOnClickListener(v -> openPopupForm());


        userRegisterBtn.setOnClickListener(v -> registerUser());

        haveAccount.setOnClickListener(v -> {
            startActivity(new Intent(this, User_LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {

        String email = emailEditText.getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if(email.isEmpty()){
            emailEditText.setError("Enter Email");
            return;
        }

        if(username.isEmpty()){
            usernameEditText.setError("Enter Username");
            return;
        }

        if(password.isEmpty()){
            passwordEditText.setError("Enter Password");
            popUptextView.setError("fill your details");
            return;
        }
        if (errorEditText.getText().toString().isEmpty()) {
//            errorEditText.setError("fill your details");
            Toast.makeText(this, "Fill all the Personal details", Toast.LENGTH_SHORT).show();
            return;
        }


        progressBar.setVisibility(View.VISIBLE);

        SupabaseAuthService service =
                ApiClient.getClient().create(SupabaseAuthService.class);

        Map<String,Object> body = new HashMap<>();
        body.put("email",email);
        body.put("create_user",true);

        Call<ResponseBody> call =
                service.sendOtp(SupabaseConfig.SUPABASE_ANON_KEY,body);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {

                progressBar.setVisibility(View.GONE);

                if(response.isSuccessful()){

                    Intent intent =
                            new Intent(User_RegisterActivity.this,OTPVerificationActivity.class);

                    intent.putExtra("email",email);
                    intent.putExtra("username",username);
                    intent.putExtra("password",password);

                    // profile data
                    intent.putExtra("fullName",fullName);
                    intent.putExtra("dob",dob);
                    intent.putExtra("age",age);
                    intent.putExtra("gender",gender);
                    intent.putExtra("blood",blood);
                    intent.putExtra("height",height);
                    intent.putExtra("weight",weight);
                    intent.putExtra("address",address);
                    intent.putExtra("occupation",occupation);
                    intent.putExtra("marital",marital);

                    startActivity(intent);

                }else{
                    Toast.makeText(User_RegisterActivity.this,"OTP Failed",Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(User_RegisterActivity.this,t.getMessage(),Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openPopupForm(){

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_user_info,null);

        builder.setView(view);
        AlertDialog dialog = builder.create();
        dialog.show();

        EditText popupname = view.findViewById(R.id.popupName);
        EditText popupdob = view.findViewById(R.id.popupDob);
        EditText popupage = view.findViewById(R.id.popupAge);
        EditText popupheight = view.findViewById(R.id.popupHeight);
        EditText popupweight = view.findViewById(R.id.popupWeight);
        EditText popupaddress = view.findViewById(R.id.popupAddress);

        Spinner popupgender = view.findViewById(R.id.popupGender);
        Spinner popupblood = view.findViewById(R.id.popupBlood);
        Spinner popupoccupation = view.findViewById(R.id.popupOccupation);
        Spinner popupmarital = view.findViewById(R.id.popupMaritalStatus);

        Button popupsave = view.findViewById(R.id.popupbtnSave);

        popupgender.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,genderList));
        popupblood.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,bloodList));
        popupoccupation.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,occupationList));
        popupmarital.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,maritalList));

        popupdob.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePicker = new DatePickerDialog(
                    this,
                    (view1, year, month, day) -> {

                        popupdob.setText(day + "/" + (month+1) + "/" + year);

                        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
                        popupage.setText(String.valueOf(currentYear-year));

                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            datePicker.show();
        });

        popupsave.setOnClickListener(v -> {

            popUptextView.setText("Your Details filled");
            popUptextView.setTextColor(getResources().getColor(R.color.green));

            errorEditText.setText(" Successfully!");
            errorEditText.setTextColor(getResources().getColor(R.color.green));





            fullName = popupname.getText().toString();
            dob = popupdob.getText().toString();
            age = popupage.getText().toString();
            gender = popupgender.getSelectedItem().toString();
            blood = popupblood.getSelectedItem().toString();
            occupation = popupoccupation.getSelectedItem().toString();
            marital = popupmarital.getSelectedItem().toString();
            height = popupheight.getText().toString();
            weight = popupweight.getText().toString();
            address = popupaddress.getText().toString();

            if(!fullName.isEmpty()  && !dob.isEmpty() && !age.isEmpty() && !height.isEmpty() && !weight.isEmpty() && !address.isEmpty() &&
                    !gender.equals("Select Gender") && !blood.equals("Select Blood Group") && !occupation.equals("Select Occupation") && !marital.equals("Select Marital Status")  ) {

                Toast.makeText(this,"Details Saved",Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }else{
                Toast.makeText(this,"Fill Details",Toast.LENGTH_SHORT).show();
            }

        });
    }
}