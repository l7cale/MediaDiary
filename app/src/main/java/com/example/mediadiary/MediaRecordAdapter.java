package com.example.mediadiary;

import androidx.core.content.ContextCompat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.content.res.ColorStateList;
import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import android.widget.RatingBar;

public class MediaRecordAdapter extends RecyclerView.Adapter<MediaRecordAdapter.ViewHolder> {

    private List<MediaRecord> list;
    private OnFinishClickListener finishListener;
    private OnItemClickListener itemClickListener;
    private OnMultiSelectListener multiSelectListener;
    private OnSelectChangeListener selectChangeListener;

    // 多选模式相关
    private boolean isMultiSelectMode = false;
    private Set<Integer> selectedIds = new HashSet<>();

    // ========== 回调接口 ==========
    public interface OnFinishClickListener {
        void onFinishClick(int position, MediaRecord record);
    }

    public interface OnItemClickListener {
        void onItemClick(int position, MediaRecord record);
    }

    public interface OnMultiSelectListener {
        void onEnterMultiSelect();
    }

    // 新增：选中状态变化回调
    public interface OnSelectChangeListener {
        void onSelectChanged();
    }

    // ========== 对外设置方法 ==========
    public void setOnFinishClickListener(OnFinishClickListener listener) {
        this.finishListener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setOnMultiSelectListener(OnMultiSelectListener listener) {
        this.multiSelectListener = listener;
    }

    // 新增：设置选中变化监听
    public void setOnSelectChangeListener(OnSelectChangeListener listener) {
        this.selectChangeListener = listener;
    }

    public MediaRecordAdapter(List<MediaRecord> list) {
        this.list = list;
    }

    // ========== 多选模式核心方法 ==========
    public void setMultiSelectMode(boolean enable) {
        isMultiSelectMode = enable;
        selectedIds.clear();
        notifyDataSetChanged();
    }

    public Set<Integer> getSelectedIds() {
        return selectedIds;
    }

    public void toggleSelect(int id) {
        if (selectedIds.contains(id)) {
            selectedIds.remove(id);
        } else {
            selectedIds.add(id);
        }
        notifyDataSetChanged();
        // 通知外部：选中状态变化了
        if (selectChangeListener != null) {
            selectChangeListener.onSelectChanged();
        }
    }

    public void selectAll(List<MediaRecord> dataList) {
        selectedIds.clear();
        for (MediaRecord record : dataList) {
            selectedIds.add(record.getId());
        }
        notifyDataSetChanged();
        // 通知外部：选中状态变化了
        if (selectChangeListener != null) {
            selectChangeListener.onSelectChanged();
        }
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

        // 基础信息绑定
        holder.tvTitle.setText(item.getTitle());
        holder.tvCategory.setText(item.getCategory());
        holder.tvStatus.setText(item.getStatus());
        holder.tvSource.setText(item.getSource());

        // 多选复选框显隐与状态
        holder.cbSelect.setVisibility(isMultiSelectMode ? View.VISIBLE : View.GONE);
        holder.cbSelect.setChecked(selectedIds.contains(item.getId()));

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
            holder.ratingBarItem.setVisibility(View.GONE);

        } else if ("在看".equals(item.getStatus())) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_tag_watching);
            holder.btnFinish.setVisibility(View.VISIBLE);
            holder.btnFinish.setEnabled(true);
            holder.btnFinish.setText("标记为已看完");
            holder.btnFinish.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.colorPrimary)
            ));
            holder.ratingBarItem.setVisibility(View.GONE);

        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_tag_finished);
            holder.btnFinish.setText("已完成");
            holder.btnFinish.setEnabled(false);
            holder.btnFinish.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#C8E6C9")));
            holder.ratingBarItem.setVisibility(View.VISIBLE);
            holder.ratingBarItem.setRating(item.getRating());
        }

        // 标记完成按钮点击
        holder.btnFinish.setOnClickListener(v -> {
            if (finishListener != null) {
                finishListener.onFinishClick(position, item);
            }
        });

        // 条目整体点击
        holder.itemView.setOnClickListener(v -> {
            if (isMultiSelectMode) {
                // 多选模式：切换选中状态
                toggleSelect(item.getId());
            } else {
                // 普通模式：跳转详情
                if (itemClickListener != null) {
                    itemClickListener.onItemClick(position, item);
                }
            }
        });

        // 条目长按：进入多选模式
        holder.itemView.setOnLongClickListener(v -> {
            if (!isMultiSelectMode && multiSelectListener != null) {
                multiSelectListener.onEnterMultiSelect();
                toggleSelect(item.getId());
            }
            return true;
        });
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbSelect;
        ImageView ivThumb;
        TextView tvTitle, tvCategory, tvStatus, tvSource;
        Button btnFinish;
        RatingBar ratingBarItem;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cbSelect = itemView.findViewById(R.id.cbSelect);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvSource = itemView.findViewById(R.id.tvSource);
            btnFinish = itemView.findViewById(R.id.btnFinish);
            ratingBarItem = itemView.findViewById(R.id.ratingBarItem);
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
