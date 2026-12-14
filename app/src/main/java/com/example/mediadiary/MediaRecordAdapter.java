package com.example.mediadiary;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MediaRecordAdapter extends RecyclerView.Adapter<MediaRecordAdapter.ViewHolder> {

    private List<MediaRecord> list;
    private OnFinishClickListener listener;

    // 回调接口
    public interface OnFinishClickListener {
        void onFinishClick(int position, MediaRecord record);
    }

    public void setOnFinishClickListener(OnFinishClickListener listener) {
        this.listener = listener;
    }

    public MediaRecordAdapter(List<MediaRecord> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_media_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MediaRecord item = list.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvCategory.setText(item.getCategory());
        holder.tvStatus.setText(item.getStatus());
        holder.tvSource.setText(item.getSource());

        // 已看完的条目，按钮置灰不可点
        if ("已看完".equals(item.getStatus())) {
            holder.btnFinish.setText("已完成");
            holder.btnFinish.setEnabled(false);
        } else {
            holder.btnFinish.setText("标记为已看完");
            holder.btnFinish.setEnabled(true);
        }

        // 按钮点击事件
        holder.btnFinish.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFinishClick(position, item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvStatus, tvSource;
        Button btnFinish;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvSource = itemView.findViewById(R.id.tvSource);
            btnFinish = itemView.findViewById(R.id.btnFinish);
        }
    }

    public void setData(List<MediaRecord> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }
}
