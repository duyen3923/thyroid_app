package com.example.benh_tuyen_giap;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.benh_tuyen_giap.api.RetrofitClient;
import com.example.benh_tuyen_giap.api.SupabaseApi;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    Button btnLogin;
    TextView tvRegister;

    private final OkHttpClient client = new OkHttpClient();
    private SupabaseApi api;
    private final Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmailPhone);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        api = RetrofitClient.getRetrofitInstance().create(SupabaseApi.class);

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            // Kiểm tra rỗng
            if (email.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Vui lòng nhập địa chỉ email", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }

            loginUser(email, password);
        });

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void loginUser(String email, String password) {
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);

        SupabaseApi api = RetrofitClient.getRetrofitInstance().create(SupabaseApi.class);
        Call<Map<String, Object>> call = api.login(body);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                try {
                    if (response.isSuccessful() && response.body() != null) {
                        Map<String, Object> data = response.body();

                        // Lấy access token (có thể null)
                        String accessToken = data.get("access_token") != null ? data.get("access_token").toString() : "";

                        // Lấy thông tin user, xử lý linh hoạt nếu API trả dạng khác
                        Object userObj = data.get("user");
                        Map<String, Object> userMap = null;
                        if (userObj instanceof Map) {
                            userMap = (Map<String, Object>) userObj;
                        } else if (userObj != null) {
                            // try convert via Gson
                            Type mapType = new TypeToken<Map<String, Object>>(){}.getType();
                            userMap = gson.fromJson(gson.toJson(userObj), mapType);
                        }

                        if (userMap != null) {

                            String userId = userMap.get("id") != null ? userMap.get("id").toString() : "";
                            Log.d("LOGIN_UUID", "Received user UUID = " + userId);

                            // Lấy user_metadata có thể null
                            String name = "Người dùng";
                            Object metadataObj = userMap.get("user_metadata");
                            if (metadataObj instanceof Map) {
                                Map<String, Object> metadataMap = (Map<String, Object>) metadataObj;
                                if (metadataMap.get("name") != null) name = metadataMap.get("name").toString();
                            }

                            // Lưu SharedPreferences an toàn
                            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(LoginActivity.this);
                            prefs.edit()
                                    .putString("userId", userId)
                                    .putString("userName", name)
                                    .putString("accessToken", accessToken)
                                    .apply();

                            Toast.makeText(LoginActivity.this, "Đăng nhập thành công! Chào " + name, Toast.LENGTH_SHORT).show();

                            // Chuyển sang MainActivity
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            Log.d("LOGIN_TEST", "Đang chuyển sang MainActivity");
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this, "Đăng nhập thành công nhưng không có thông tin user.", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        // Lấy lỗi từ Supabase (an toàn)
                        String errorMsg = "Đăng nhập thất bại!";
                        try {
                            if (response.errorBody() != null) {
                                errorMsg = response.errorBody().string();
                            }
                        } catch (IOException ioe) {
                            Log.e("LOGIN_PARSE_ERR", "Không thể đọc errorBody", ioe);
                        }
                        Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Log.e("LOGIN_EXCEPTION", "Lỗi xử lý response", e);
                    Toast.makeText(LoginActivity.this, "Lỗi khi xử lý phản hồi đăng nhập: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Log.d("SUPABASE", BuildConfig.SUPABASE_URL);

                String msg = t != null && t.getMessage() != null ? t.getMessage() : "Lỗi kết nối";
                Toast.makeText(LoginActivity.this, "Lỗi mạng: " + msg, Toast.LENGTH_LONG).show();
                Log.e("LOGIN_FAIL", "onFailure: " + msg, t);
            }
        });
    }



}
