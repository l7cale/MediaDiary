package com.example.mediadiary;

import androidx.core.content.ContextCompat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.content.res.ColorStateList;
import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;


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

        // 加载缩略图
        String imagePath = item.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            if (bitmap != null) {
                holder.ivThumb.setImageBitmap(bitmap);
            } else {
                holder.ivThumb.setImageResource(android.R.color.darker_gray);
            }
        } else {
            holder.ivThumb.setImageResource(android.R.color.darker_gray);
        }

        // 状态标签与按钮样式联动
        if ("想看".equals(item.getStatus())) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_tag_wish);
            holder.btnFinish.setVisibility(View.VISIBLE);
            holder.btnFinish.setEnabled(true);
            holder.btnFinish.setText("标记为已看完");
            holder.btnFinish.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.colorPrimary)
            ));
        } else if ("在看".equals(item.getStatus())) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_tag_watching);
            holder.btnFinish.setVisibility(View.VISIBLE);
            holder.btnFinish.setEnabled(true);
            holder.btnFinish.setText("标记为已看完");
            holder.btnFinish.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.colorPrimary)
            ));
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_tag_finished);
            holder.btnFinish.setText("已完成");
            holder.btnFinish.setEnabled(false);
            holder.btnFinish.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#C8E6C9")));
        }

        // 按钮点击事件
        holder.btnFinish.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFinishClick(position, item);
            }
        });

        // 整条点击事件（跳详情）
        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(position, item);
            }
        });
    }

    // 新增：条目点击回调
    private OnItemClickListener itemClickListener;
    public interface OnItemClickListener {
        void onItemClick(int position, MediaRecord record);
    }
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvTitle, tvCategory, tvStatus, tvSource;
        Button btnFinish;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvSource = itemView.findViewById(R.id.tvSource);
            btnFinish = itemView.findViewById(R.id.btnFinish);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void setData(List<MediaRecord> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }
}
