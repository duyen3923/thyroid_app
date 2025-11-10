package com.example.benh_tuyen_giap.api;

import com.example.benh_tuyen_giap.models.PredictionResponse;
import com.example.benh_tuyen_giap.models.User;
import com.example.benh_tuyen_giap.models.UserResponse;

import java.util.HashMap;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {

    // API đăng ký
    @POST("auth/register")
    Call<User> registerUser(@Body User user);

    @GET("auth/user/{id}")
    Call<UserResponse> getUserById(@Path("id") int userId);


    @POST("predict/predict-thyroid")
    Call<ResponseBody> predict(@Body HashMap<String, Object> body);

    @GET("predict/prediction-history/{userId}")
    Call<PredictionResponse> getPredictionHistory(@Path("userId") int userId);

    @DELETE("predict/predictions/{id}")
    Call<Void> deletePrediction(@Path("id") int predictionId);


}
