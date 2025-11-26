package com.example.benh_tuyen_giap.api;

import com.example.benh_tuyen_giap.models.Information;
import com.example.benh_tuyen_giap.models.Prediction;
import com.example.benh_tuyen_giap.models.PredictionResponse;
import com.example.benh_tuyen_giap.models.Profile;


import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseApi {

    // --- GoTrue signup
    @POST("/auth/v1/signup")
    Call<Map<String, Object>> register(@Body Map<String, Object> body);

    // --- GoTrue login
    @POST("/auth/v1/token?grant_type=password")
    Call<Map<String, Object>> login(@Body Map<String, Object> body);


    // --- Get user by ID from PostgREST
    @GET("/rest/v1/profile")
    Call<List<Profile>> getUserById(@Query(value = "id", encoded=true) String idFilter);


    // --- Add prediction
    @POST("/rest/v1/predictions")
    Call<PredictionResponse> addPrediction(@Body PredictionResponse prediction);

    // Lịch sử dự đoán
    @GET("/rest/v1/prediction")
    Call<List<Prediction>> getPredictionHistory(@Query(value = "userId", encoded=true) String userIdFilter);


    // --- Delete prediction
    @DELETE("/rest/v1/prediction")
    Call<Void> deletePrediction(@Query("id") String idFilter);

    // Lấy danh sách information
    @GET("/rest/v1/information")
    Call<List<Information>> getInformation(@Query("select") String select);

}
