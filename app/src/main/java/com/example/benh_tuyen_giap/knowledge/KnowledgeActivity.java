package com.example.benh_tuyen_giap.knowledge;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.benh_tuyen_giap.R;
import com.example.benh_tuyen_giap.models.Information;

import java.util.ArrayList;
import java.util.List;

public class KnowledgeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_knowledge);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewQA);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<Information> data = new ArrayList<>();
        QuestionAnswerAdapter adapter = new QuestionAnswerAdapter(data);
        recyclerView.setAdapter(adapter);
    }
}
