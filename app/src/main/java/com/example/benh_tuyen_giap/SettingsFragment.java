package com.example.benh_tuyen_giap;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        View btnLogout = view.findViewById(R.id.btnLogout);
        View btnAccountInfo = view.findViewById(R.id.btnAccountInfo);

        // 🔹 Đăng xuất
        btnLogout.setOnClickListener(v -> showLogoutDialog());

        // 🔹 Mở trang thông tin tài khoản
        btnAccountInfo.setOnClickListener(v -> {
            AccountInfoFragment infoFragment = new AccountInfoFragment();

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_overlay, infoFragment)  // 👈 mở đè lên overlay
                    .addToBackStack(null)
                    .commit();

            // Hiển thị overlay
            View overlay = requireActivity().findViewById(R.id.fragment_overlay);
            if (overlay != null) overlay.setVisibility(View.VISIBLE);
        });

        return view;
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất không?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.clear();
                    editor.apply();

                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
