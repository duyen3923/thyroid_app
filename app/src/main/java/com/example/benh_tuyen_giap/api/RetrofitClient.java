package com.example.benh_tuyen_giap.api;

import com.example.benh_tuyen_giap.BuildConfig;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;

public class RetrofitClient {

    private static final String BASE_URL = "https://dswneifqqyjhjuglfjyq.supabase.co/";
    private static Retrofit retrofit;

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(new Interceptor() {
                        @Override
                        public Response intercept(Chain chain) throws IOException {
                            Request original = chain.request();

                            Request.Builder builder = original.newBuilder();

                            builder.header("apikey", BuildConfig.ANON_KEY);
                            builder.header("Authorization", "Bearer " + BuildConfig.ANON_KEY);
                            builder.header("Content-Type", "application/json");

                            Request request = builder.build();

                            // Log URL + headers
                            android.util.Log.d("RetrofitDebug", "ANON KEY = " + BuildConfig.ANON_KEY);

                            android.util.Log.d("RetrofitDebug", "Request URL: " + request.url());
                            android.util.Log.d("RetrofitDebug", "Request Headers: " + request.headers());

                            Response response = chain.proceed(request);

// Log response code
                            android.util.Log.d("RetrofitDebug", "Response code: " + response.code());

// Log full error body
                            ResponseBody responseBodyCopy = response.peekBody(Long.MAX_VALUE);
                            android.util.Log.e("RetrofitError", "Error body: " + responseBodyCopy.string());

                            return response;

                        }
                    })
                    .build();


            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }
}
