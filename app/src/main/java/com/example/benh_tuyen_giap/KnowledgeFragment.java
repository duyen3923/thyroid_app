package com.example.benh_tuyen_giap;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.benh_tuyen_giap.knowledge.QuestionAnswer;
import com.example.benh_tuyen_giap.knowledge.QuestionAnswerAdapter;
import java.util.ArrayList;
import java.util.List;

public class KnowledgeFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_knowledge, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewQA);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        List<QuestionAnswer> data = new ArrayList<>();
        data.add(new QuestionAnswer("Tuyến giáp là gì?", "Tuyến giáp là một tuyến nội tiết nằm ở cổ, có vai trò điều hòa chuyển hóa trong cơ thể."));
        data.add(new QuestionAnswer("Các bệnh thường gặp của tuyến giáp?", "Các bệnh thường gặp gồm: cường giáp, suy giáp, bướu giáp, viêm tuyến giáp."));
        data.add(new QuestionAnswer("Khi nào nên đi khám tuyến giáp?", "Khi có các triệu chứng như: cổ to, mệt mỏi, sụt cân, tăng cân bất thường, tim đập nhanh, v.v."));
        data.add(new QuestionAnswer("Tuyến giáp ảnh hưởng gì đến sức khỏe?", "Tuyến giáp ảnh hưởng đến chuyển hóa, tim mạch, thần kinh, sinh sản và nhiều chức năng khác."));
        data.add(new QuestionAnswer("Làm sao để phòng ngừa bệnh tuyến giáp?", "Ăn đủ i-ốt, kiểm tra sức khỏe định kỳ, tránh stress kéo dài, giữ cân nặng hợp lý."));
        data.add(new QuestionAnswer("Demo: Vai trò của tuyến giáp?", "Tuyến giáp giúp điều hòa quá trình trao đổi chất, phát triển trí não và thể chất."));
        data.add(new QuestionAnswer("Demo: Dấu hiệu bất thường của tuyến giáp?", "Cổ to, mệt mỏi, thay đổi cân nặng, rối loạn kinh nguyệt, rụng tóc, v.v."));
        QuestionAnswerAdapter adapter = new QuestionAnswerAdapter(data);
        recyclerView.setAdapter(adapter);
        return view;
    }
}
