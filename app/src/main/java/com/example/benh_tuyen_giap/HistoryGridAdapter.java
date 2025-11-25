package com.example.benh_tuyen_giap;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.benh_tuyen_giap.models.Prediction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryGridAdapter extends RecyclerView.Adapter<HistoryGridAdapter.HistoryViewHolder> {
    private final List<Prediction> items;

    public HistoryGridAdapter(List<Prediction> items) {
        this.items = items;
    }

    public interface OnItemClickListener {
        void onItemClick(Prediction item);
    }

    private OnItemClickListener listener;
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.history_prediction_item, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        Prediction item = items.get(position);

        // ===== Format ngày =====
        String dateText = "Ngày: ";
        if (item.getCreatedAt() != null) {
            try {
                // Parse ISO 8601 từ Supabase: 2025-11-24T07:14:19.209
                SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault());
                Date parsedDate = isoFormat.parse(item.getCreatedAt().toString());

                // Format hiển thị: dd/MM/yyyy
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                dateText += outputFormat.format(parsedDate);

            } catch (Exception e) {
                // Nếu có lỗi thì dùng chuỗi gốc
                dateText += item.getCreatedAt().toString();
            }
        } else {
            dateText += "N/A";
        }

        holder.tvDate.setText(dateText);

        // ===== Kết quả =====
        holder.tvResult.setText("Kết quả: " + safeText(item.getResult()));

        // ===== Hiển thị hormone, thay null bằng dấu "-" =====
        holder.tvHormone.setText(
                "TSH: " + safeValue(item.getTsh()) +
                        " | T3: " + safeValue(item.getT3()) +
                        " | TT4: " + safeValue(item.getTt4()) +
                        " | TFI: " + safeValue(item.getTfi())
        );

        // ===== Xử lý click item =====
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // ================== Tiện ích xử lý giá trị null ==================

    private String safeValue(Float value) {
        return value != null ? String.valueOf(value) : "-";
    }

    private String safeText(String text) {
        return (text != null && !text.trim().isEmpty()) ? text : "-";
    }

    // ================== ViewHolder ==================
    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvResult, tvHormone;
        HistoryViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvResult = itemView.findViewById(R.id.tvHistoryResult);
            tvHormone = itemView.findViewById(R.id.tvHistoryHormone);
        }
    }
}
