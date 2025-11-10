package com.example.benh_tuyen_giap;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.benh_tuyen_giap.api.ApiService;
import com.example.benh_tuyen_giap.api.RetrofitClient;
import com.example.benh_tuyen_giap.models.Prediction;
import com.example.benh_tuyen_giap.models.PredictionResponse;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistoryGrid;
    private HistoryGridAdapter adapter;

    private final List<Prediction> historyItems = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        rvHistoryGrid = view.findViewById(R.id.rvHistoryGrid);
        rvHistoryGrid.setLayoutManager(new LinearLayoutManager(getContext()));


        adapter = new HistoryGridAdapter(historyItems);
        adapter.setOnItemClickListener(item -> {
                Bundle args = new Bundle();
                args.putSerializable(PredictionHistoryDetailFragment.ARG_ITEM, item);
                PredictionHistoryDetailFragment detailFragment = new PredictionHistoryDetailFragment();
                detailFragment.setArguments(args);
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_overlay, detailFragment)
                        .addToBackStack(null)
                        .commit();

                View fragmentOverlay = requireActivity().findViewById(R.id.fragment_overlay);
                if (fragmentOverlay != null) fragmentOverlay.setVisibility(View.VISIBLE);

            // ✅ Lắng nghe tín hiệu refresh từ fragment chi tiết
            getParentFragmentManager().setFragmentResultListener(
                    "refresh_history",
                    getViewLifecycleOwner(),
                    (requestKey, bundle) -> refreshHistory()
            );


        });

        rvHistoryGrid.setAdapter(adapter);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        int userId = prefs.getInt("userId", -1);
        if (userId != -1) {
            loadPredictionHistory(userId);
        } else {
            Toast.makeText(getContext(), "Không tìm thấy người dùng!", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void loadPredictionHistory(int userId) {
        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        Call<PredictionResponse> call = apiService.getPredictionHistory(userId);

        call.enqueue(new Callback<PredictionResponse>() {
            @Override
            public void onResponse(Call<PredictionResponse> call, Response<PredictionResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Log.d("API_HISTORY_DATA", new Gson().toJson(response.body().getData()));

                    List<Prediction> predictions = response.body().getData();
                    historyItems.clear();

                    if (predictions != null) {
                        for (Prediction p : predictions) {
                            // Format ngày
                            String date = "N/A";
                            if (p.getCreatedAt() != null) {
                                try {
                                    date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                            .format(p.getCreatedAt());
                                } catch (Exception e) {
                                    date = p.getCreatedAt().toString();
                                }
                            }

                            // Ghi log ra kiểm tra dữ liệu
                            Log.d("HISTORY_ITEM", "Ngày: " + date +
                                    " | KQ: " + p.getResult() +
                                    " | TSH=" + p.getTsh() +
                                    " | T3=" + p.getT3() +
                                    " | TT4=" + p.getTt4() +
                                    " | TFI=" + p.getTfi());

                            // ✅ Thêm trực tiếp đối tượng Prediction vào danh sách
                            historyItems.add(p);
                        }
                    }

                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(getContext(), "Không có dữ liệu dự đoán!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PredictionResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi tải lịch sử: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    public void refreshHistory() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        int userId = prefs.getInt("userId", -1);
        if (userId != -1) {
            loadPredictionHistory(userId);
        }
    }


}
