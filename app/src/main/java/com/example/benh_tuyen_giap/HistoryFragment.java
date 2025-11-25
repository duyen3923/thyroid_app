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

import com.example.benh_tuyen_giap.api.RetrofitClient;
import com.example.benh_tuyen_giap.api.SupabaseApi;
import com.example.benh_tuyen_giap.models.Prediction;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
        rvHistoryGrid.setAdapter(adapter);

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

            // Lắng nghe refresh
            getParentFragmentManager().setFragmentResultListener(
                    "refresh_history",
                    getViewLifecycleOwner(),
                    (requestKey, bundle) -> refreshHistory()
            );
        });

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        String userId = prefs.getString("userId", "");

        if (!userId.isEmpty()) {
            loadPredictionHistory(userId);
        } else {
            Toast.makeText(getContext(), "Không tìm thấy người dùng!", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void loadPredictionHistory(String userId) {
        SupabaseApi api = RetrofitClient.getRetrofitInstance().create(SupabaseApi.class);

        // Thêm "eq." để filter đúng userId trong PostgREST
        Call<List<Prediction>> call = api.getPredictionHistory("eq." + userId);

        call.enqueue(new Callback<List<Prediction>>() {
            @Override
            public void onResponse(Call<List<Prediction>> call, Response<List<Prediction>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Prediction> predictions = response.body();
                    historyItems.clear();

                    for (Prediction p : predictions) {
                        String date = "N/A";

                        if (p.getCreatedAt() != null) {
                            try {
                                // Parse ISO date từ Supabase
                                SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault());
                                Date parsedDate = isoFormat.parse(p.getCreatedAt());

                                // Format sang dd/MM/yyyy
                                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                                date = outputFormat.format(parsedDate);

                            } catch (Exception e) {
                                date = p.getCreatedAt(); // fallback
                            }
                        }

                        Log.d("HISTORY_ITEM", "Ngày: " + date +
                                " | KQ: " + p.getResult() +
                                " | TSH=" + p.getTsh() +
                                " | T3=" + p.getT3() +
                                " | TT4=" + p.getTt4() +
                                " | TFI=" + p.getTfi());

                        historyItems.add(p);
                    }

                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Prediction>> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi tải lịch sử: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    public void refreshHistory() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        String userId = prefs.getString("userId", "");
        if (!userId.isEmpty()) {
            loadPredictionHistory(userId);
        }
    }
}
