package com.example.benh_tuyen_giap;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.benh_tuyen_giap.api.ApiService;
import com.example.benh_tuyen_giap.api.RetrofitClient;
import com.example.benh_tuyen_giap.api.SupabaseApi;
import com.example.benh_tuyen_giap.models.Prediction;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PredictionHistoryDetailFragment extends Fragment {
    public static final String ARG_ITEM = "history_item";
    private Prediction prediction;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history_detail, container, false);

        // Nhận dữ liệu từ Bundle
        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_ITEM)) {
            prediction = (Prediction) args.getSerializable(ARG_ITEM);
        }

        // Gán dữ liệu vào giao diện
        if (prediction != null) {

            String dateText = "Ngày: ";
            try {
                SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault());
                SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

                // Parse chuỗi ISO từ Supabase
                String isoString = prediction.getCreatedAt().toString();
                dateText += out.format(iso.parse(isoString));

            } catch (Exception e) {
                // fallback nếu lỗi
                dateText += prediction.getCreatedAt().toString();
            }
            ((TextView) view.findViewById(R.id.tvDetailDate)).setText(dateText);
            ((TextView) view.findViewById(R.id.tvDetailResult)).setText("Kết quả: " + safeText(prediction.getResult()));
            ((TextView) view.findViewById(R.id.tvDetailTSH)).setText("TSH: " + safeValue(prediction.getTsh()));
            ((TextView) view.findViewById(R.id.tvDetailT3)).setText("T3: " + safeValue(prediction.getT3()));
            ((TextView) view.findViewById(R.id.tvDetailTT4)).setText("TT4: " + safeValue(prediction.getTt4()));
            ((TextView) view.findViewById(R.id.tvDetailTFI)).setText("TFI: " + safeValue(prediction.getTfi()));

            // Các trường boolean
            ((TextView) view.findViewById(R.id.tvThyroxine)).setText("Đang dùng thuốc thyroxine: " + (prediction.isOnThyroxine() ? "Có" : "Không"));
            ((TextView) view.findViewById(R.id.tvPregnant)).setText("Đang mang thai: " + (prediction.isPregnant() ? "Có" : "Không"));
            ((TextView) view.findViewById(R.id.tvSurgery)).setText("Từng phẫu thuật tuyến giáp: " + (prediction.isThyroidSurgery() ? "Có" : "Không"));
            ((TextView) view.findViewById(R.id.tvIodine)).setText("Từng điều trị iod phóng xạ (I-131): " + (prediction.isI131Treatment() ? "Có" : "Không"));
            ((TextView) view.findViewById(R.id.tvTumor)).setText("Có khối u tuyến giáp: " + (prediction.isTumor() ? "Có" : "Không"));
            ((TextView) view.findViewById(R.id.tvPsychology)).setText("Có vấn đề tâm lý: " + (prediction.isPsych() ? "Có" : "Không"));
            ((TextView) view.findViewById(R.id.tvHypo)).setText("Nghi suy giáp: " + (prediction.isQueryHypothyroid() ? "Có" : "Không"));
            ((TextView) view.findViewById(R.id.tvHyper)).setText("Nghi cường giáp: " + (prediction.isQueryHyperthyroid() ? "Có" : "Không"));
        }

        // Ẩn bottom nav khi mở chi tiết
        View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);

        // Nút quay lại
        view.findViewById(R.id.btnBackDetail).setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().popBackStack();
            View bottomNav2 = requireActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav2 != null) bottomNav2.setVisibility(View.VISIBLE);
        });

        // ✅ Nút xóa dự đoán
        Button btnDelete = view.findViewById(R.id.btnDeletePrediction);
        btnDelete.setOnClickListener(v -> confirmDelete());

        return view;
    }

    // ===== Hiển thị hộp thoại xác nhận xoá =====
    private void confirmDelete() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận xoá")
                .setMessage("Bạn có chắc chắn muốn xoá dự đoán này không?")
                .setPositiveButton("Đồng ý", (dialog, which) -> deletePrediction())
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // ===== Gọi API xoá =====
    private void deletePrediction() {
        if (prediction == null || prediction.getId() <= 0) {
            Toast.makeText(getContext(), "Lỗi khi xóa dự đoán!!", Toast.LENGTH_SHORT).show();
            return;
        }

        SupabaseApi api = RetrofitClient.getRetrofitInstance().create(SupabaseApi.class);
        Call<Void> call = api.deletePrediction("eq." + prediction.getId());


        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Xoá dự đoán thành công!", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().setFragmentResult("refresh_history", new Bundle());

                    // ✅ Quay lại màn lịch sử
                    requireActivity().getSupportFragmentManager().popBackStack();

                    //                   requireActivity().getSupportFragmentManager().popBackStack(); // quay lại danh sách
                    View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
                } else {
                    Log.e("DELETE_API", "Phản hồi lỗi: " + response.code());
                    Toast.makeText(getContext(), "Xoá thất bại!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("DELETE_ERROR", "Lỗi khi xoá dự đoán", t);
                Toast.makeText(getContext(), "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String safeValue(Float value) {
        return value != null ? String.valueOf(value) : "-";
    }

    private String safeText(String text) {
        return (text != null && !text.trim().isEmpty()) ? text : "-";
    }
}
