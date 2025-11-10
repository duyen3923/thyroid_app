package com.example.benh_tuyen_giap;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import android.content.SharedPreferences;
import android.preference.PreferenceManager;



public class LoginActivity extends AppCompatActivity {

    EditText edtEmailPhone, edtPassword;
    Button btnLogin;
    TextView tvRegister;


    private static final String BASE_URL = BuildConfig.BASE_URL + "/auth/login";
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmailPhone = findViewById(R.id.edtEmailPhone);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> {
            String phone = edtEmailPhone.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            // Kiểm tra rỗng
            if (phone.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }

            loginUser(phone, password);
        });

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void loginUser(String phone, String password) {
        JSONObject json = new JSONObject();
        try {
            json.put("phone", phone);
            json.put("password", password);
        } catch (JSONException e) {
            Toast.makeText(LoginActivity.this, "Lỗi khi tạo dữ liệu đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json"),//; charset=utf-8
                json.toString()
        );

        Request request = new Request.Builder()
                .url(BASE_URL)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(LoginActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String resp = response.body().string();

                runOnUiThread(() -> {
                    try {
                        if (response.isSuccessful()) {
                            JSONObject obj = new JSONObject(resp);
                            JSONObject userObj = obj.optJSONObject("user");
                            if (userObj != null) {
                                int userId = userObj.optInt("id", -1);
                                String name = userObj.optString("name", "Người dùng");

                                // ✅ Lưu userId và tên vào SharedPreferences để dùng ở các màn khác
                                SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(LoginActivity.this);
                                prefs.edit()
                                        .putInt("userId", userId)
                                        .putString("userName", name)
                                        .apply();

                                Toast.makeText(LoginActivity.this, "Đăng nhập thành công! Chào " + name, Toast.LENGTH_SHORT).show();

                                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(LoginActivity.this, "Không lấy được thông tin người dùng!", Toast.LENGTH_SHORT).show();
                            }

                        } else {
                            // Parse lỗi trả về từ server
                            JSONObject errorObj = null;
                            try {
                                errorObj = new JSONObject(resp);
                            } catch (JSONException ignored) {}

                            String errorMsg = "Đăng nhập thất bại!";
                            if (errorObj != null) {
                                String serverError = errorObj.optString("error", "");
                                if (serverError.contains("chưa được đăng ký")) {
                                    errorMsg = "Số điện thoại chưa được đăng ký!";
                                } else if (serverError.contains("không chính xác")) {
                                    errorMsg = "Mật khẩu không đúng, vui lòng nhập lại!";
                                } else {
                                    errorMsg = serverError;
                                }
                            }

                            Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(LoginActivity.this, "Lỗi xử lý phản hồi từ server", Toast.LENGTH_SHORT).show();
                    }
                });
            }

        });
    }
}
