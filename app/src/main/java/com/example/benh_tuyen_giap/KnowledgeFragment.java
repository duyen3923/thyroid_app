package com.example.benh_tuyen_giap;

import android.os.Bundle;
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
import com.example.benh_tuyen_giap.knowledge.QuestionAnswerAdapter;
import com.example.benh_tuyen_giap.models.Information;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KnowledgeFragment extends Fragment {

    private RecyclerView recyclerView;
    private QuestionAnswerAdapter adapter;
    private List<Information> listQA = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_knowledge, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewQA);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new QuestionAnswerAdapter(listQA);
        recyclerView.setAdapter(adapter);

        loadInformationFromSupabase();

        return view;
    }

    private void loadInformationFromSupabase() {
        SupabaseApi api = RetrofitClient.getRetrofitInstance().create(SupabaseApi.class);

        // Gọi API với select=*
        api.getInformation("*").enqueue(new Callback<List<Information>>() {
            @Override
            public void onResponse(Call<List<Information>> call, Response<List<Information>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listQA.clear();
                    for (Information info : response.body()) {
                        listQA.add(new Information(info.question, info.answer));
                    }
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(getContext(), "Không thể tải dữ liệu! Code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Information>> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
