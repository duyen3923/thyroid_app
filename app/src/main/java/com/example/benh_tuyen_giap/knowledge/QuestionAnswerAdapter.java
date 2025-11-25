package com.example.benh_tuyen_giap.knowledge;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.benh_tuyen_giap.R;
import com.example.benh_tuyen_giap.models.Information;

import java.util.List;

public class QuestionAnswerAdapter extends RecyclerView.Adapter<QuestionAnswerAdapter.QAViewHolder> {
    private final List<Information> items;

    public QuestionAnswerAdapter(List<Information> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public QAViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_question_answer, parent, false);
        return new QAViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QAViewHolder holder, int position) {
        Information qa = items.get(position);
        holder.tvQuestion.setText(qa.question);
        holder.tvAnswer.setText(qa.answer);
        holder.tvAnswer.setVisibility(qa.expanded ? View.VISIBLE : View.GONE);
        holder.tvQuestion.setOnClickListener(v -> {
            qa.expanded = !qa.expanded;
            notifyItemChanged(position);
        });
        // Đã xóa Toast debug
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class QAViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestion, tvAnswer;
        QAViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            tvAnswer = itemView.findViewById(R.id.tvAnswer);
        }
    }
}
