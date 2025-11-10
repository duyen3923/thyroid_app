package com.example.benh_tuyen_giap.knowledge;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.benh_tuyen_giap.R;
import java.util.ArrayList;
import java.util.List;

public class KnowledgeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_knowledge);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewQA);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<QuestionAnswer> data = new ArrayList<>();
        data.add(new QuestionAnswer("Tuyến giáp là gì?", "Tuyến giáp là một tuyến nội tiết nằm ở cổ, có vai trò điều hòa chuyển hóa trong cơ thể."));
        data.add(new QuestionAnswer("Các bệnh thường gặp của tuyến giáp?", "Các bệnh thường gặp gồm: cường giáp, suy giáp, bướu giáp, viêm tuyến giáp."));
        data.add(new QuestionAnswer("Khi nào nên đi khám tuyến giáp?", "Khi có các triệu chứng như: cổ to, mệt mỏi, sụt cân, tăng cân bất thường, tim đập nhanh, v.v."));
        data.add(new QuestionAnswer("Tuyến giáp ảnh hưởng gì đến sức khỏe?", "Tuyến giáp ảnh hưởng đến chuyển hóa, tim mạch, thần kinh, sinh sản và nhiều chức năng khác."));
        data.add(new QuestionAnswer("Làm sao để phòng ngừa bệnh tuyến giáp?", "Ăn đủ i-ốt, kiểm tra sức khỏe định kỳ, tránh stress kéo dài, giữ cân nặng hợp lý."));
        data.add(new QuestionAnswer("Demo: Vai trò của tuyến giáp?", "Tuyến giáp giúp điều hòa quá trình trao đổi chất, phát triển trí não và thể chất."));
        data.add(new QuestionAnswer("Demo: Dấu hiệu bất thường của tuyến giáp?", "Cổ to, mệt mỏi, thay đổi cân nặng, rối loạn kinh nguyệt, rụng tóc, v.v."));
        data.add(new QuestionAnswer("Thông tin thêm 1", "Đáp án cho thông tin thêm 1."));
        data.add(new QuestionAnswer("Thông tin thêm 2", "Đáp án cho thông tin thêm 2."));
        data.add(new QuestionAnswer("Thông tin thêm 3", "Đáp án cho thông tin thêm 3."));
        data.add(new QuestionAnswer("Thông tin thêm 4", "Đáp án cho thông tin thêm 4."));
        data.add(new QuestionAnswer("Thông tin thêm 5", "Đáp án cho thông tin thêm 5."));
        QuestionAnswerAdapter adapter = new QuestionAnswerAdapter(data);
        recyclerView.setAdapter(adapter);
    }
}
