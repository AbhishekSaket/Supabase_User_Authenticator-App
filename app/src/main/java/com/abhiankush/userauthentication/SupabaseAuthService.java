package com.abhiankush.userauthentication;

import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public interface SupabaseAuthService {

    // =========================
    // 1️⃣ SEND OTP
    // =========================
    @Headers({
            "Content-Type: application/json"
    })
    @POST("auth/v1/otp")
    Call<ResponseBody> sendOtp(
            @Header("apikey") String apiKey,
            @Body Map<String, Object> body
    );


    // =========================
    // 2️⃣ VERIFY OTP (CORRECTED)
    // =========================
    @Headers({
            "Content-Type: application/json"
    })
    @POST("auth/v1/verify")
    Call<ResponseBody> verifyOtp(
            @Header("apikey") String apiKey,
            @Body Map<String, String> body
    );


    // =========================
    // 3️⃣ LOGIN
    // =========================
    @Headers({
            "Content-Type: application/json"
    })
    @POST("auth/v1/token?grant_type=password")
    Call<ResponseBody> login(
            @Header("apikey") String apiKey,
            @Body Map<String, String> body
    );


    // =========================
    // 4️⃣ SET PASSWORD
    // =========================
    @Headers({
            "Content-Type: application/json"
    })
    @PUT("auth/v1/user")
    Call<ResponseBody> setPassword(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearerToken,
            @Body Map<String, String> body
    );


    // =========================
    // 5️⃣ INSERT USER DATA
    // =========================
//    @Headers({
//            "Content-Type: application/json",
//            "Prefer: return=minimal"
//    })
//    @POST("rest/v1/users")
//    Call<ResponseBody> insertUserData(
//            @Header("apikey") String apiKey,
//            @Header("Authorization") String bearerToken,
//            @Body Map<String, Object> body
//    );

    @Headers({
            "Content-Type: application/json",
            "Prefer: return=minimal"
    })
    @POST("rest/v1/users")
    Call<ResponseBody> insertUserData(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearerToken,
            @Body Map<String, Object> body
    );


    // =========================
    // 6️⃣ GET USER BY EMAIL
    // =========================
    @GET("rest/v1/users")
    Call<JsonArray> getUserByEmail(
            @Header("Authorization") String token,
            @Header("apikey") String apiKey,
            @Query("email") String email
    );





    // =========================
    // for the User_login Page
    // =========================
    @Headers({
            "Content-Type: application/json"
    })
    @POST("auth/v1/token?grant_type=password")
    Call<JsonObject> loginUser(
            @Header("apikey") String apiKey,
            @Body JsonObject body
    );
}