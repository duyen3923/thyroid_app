package com.example.benh_tuyen_giap;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.benh_tuyen_giap.api.RetrofitClient;
import com.example.benh_tuyen_giap.api.SupabaseApi;
import com.example.benh_tuyen_giap.models.User;
import com.google.android.material.button.MaterialButton;

import java.util.List;

import java.text.SimpleDateFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AccountInfoFragment extends Fragment {

    private TextView tvName, tvPhone, tvEmail, tvGender, tvCreatedAt;
    private MaterialButton btnEdit;
    private ImageButton btnBack;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account_info, container, false);

        tvName = view.findViewById(R.id.tvName);
        tvPhone = view.findViewById(R.id.tvPhone);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvGender = view.findViewById(R.id.tvGender);
//        btnEdit = view.findViewById(R.id.btnEdit);
        btnBack = view.findViewById(R.id.btnBackAccount);

        // Ẩn bottom navigation khi vào trang thông tin
        View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);

        // Nút quay lại
        btnBack.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().popBackStack();
            View bottomNav2 = requireActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav2 != null) bottomNav2.setVisibility(View.VISIBLE);
        });

        // If userId is present, load user info from API.
//        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
//        String userId = prefs.getString("userId", "");
//        if (userId.isEmpty()) {
//            loadUserFromApi(userId);
//        } else {
//            Toast.makeText(getContext(), "Không tìm thấy thông tin người dùng!", Toast.LENGTH_SHORT).show();
//        }
//
//        return view;
//    }
//        SupabaseApi api = RetrofitClient.getRetrofitInstance().create(SupabaseApi.class);
//        Call<List<User>> call = api.getUserById(userId);
//        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
//        call.enqueue(new Callback<List<User>>() {
//
//            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
//                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
//                    User user = response.body().get(0);
//                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
//                    User user = response.body().getData();
//                    if (user != null) {
//                        showUserInfo(user);
//                    }
//                } else {
//                    Toast.makeText(getContext(), "Không thể tải thông tin người dùng!", Toast.LENGTH_SHORT).show();
//                }
//            }
//            public void onFailure(Call<List<User>> call, Throwable t) {
//            @Override
//            public void onFailure(Call<UserResponse> call, Throwable t) {
//                Log.e("API_ERROR", "Lỗi tải thông tin người dùng", t);
//                Toast.makeText(getContext(), "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
//            }
//        });
//    }
//
//    private void showUserInfo(User user) {
//        tvName.setText(user.getName() != null ? user.getName() : "");
//        tvPhone.setText(user.getPhone() != null ? user.getPhone() : "");
//        tvEmail.setText(user.getEmail() != null ? user.getEmail() : "");
//        tvGender.setText(user.getGender() == null ? "" : (user.getGender() ? "Nam" : "Nữ"));
//    }
//

        return view;
    }
}

