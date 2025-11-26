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
import com.example.benh_tuyen_giap.models.Profile;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AccountInfoFragment extends Fragment {

    private TextView tvName, tvPhone, tvEmail, tvGender, tvCreatedAt;
    private ImageButton btnBack;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account_info, container, false);

        tvName = view.findViewById(R.id.tvName);
        tvPhone = view.findViewById(R.id.tvPhone);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvGender = view.findViewById(R.id.tvGender);

        btnBack = view.findViewById(R.id.btnBackAccount);

        // Ẩn bottom navigation khi vào màn hình
        View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);

        // Nút quay lại
        btnBack.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().popBackStack();
            View bottomNav2 = requireActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav2 != null) bottomNav2.setVisibility(View.VISIBLE);
        });

        // Lấy userId trong SharedPreferences
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        String userId = prefs.getString("userId", "");

        if (!userId.isEmpty()) {
            loadUserInfo(userId);
        } else {
            Toast.makeText(getContext(), "Không tìm thấy userId!", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void loadUserInfo(String userId) {

        SupabaseApi api = RetrofitClient.getRetrofitInstance().create(SupabaseApi.class);
        Call<List<Profile>> call = api.getUserById("eq." + userId);

        call.enqueue(new Callback<List<Profile>>() {
            @Override
            public void onResponse(Call<List<Profile>> call, Response<List<Profile>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Profile user = response.body().get(0);
                    showUserInfo(user);
                } else {
                    Toast.makeText(getContext(),
                            "Không tải được thông tin người dùng!",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Profile>> call, Throwable t) {
                Log.e("API_ERROR", "Lỗi tải thông tin user: ", t);
                Toast.makeText(getContext(),
                        "Lỗi mạng: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void showUserInfo(Profile user) {
        tvName.setText(user.getName() != null ? user.getName() : "");
        tvPhone.setText(user.getPhone() != null ? user.getPhone() : "");
        tvEmail.setText(user.getEmail() != null ? user.getEmail() : "");

        // Giới tính: true = Nam, false = Nữ
        if (user.getGender() == null) {
            tvGender.setText("");
        } else {
            tvGender.setText(user.getGender() ? "Nam" : "Nữ");
        }
    }
}
