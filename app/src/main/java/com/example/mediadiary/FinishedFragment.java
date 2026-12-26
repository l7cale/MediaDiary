package com.example.mediadiary;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FinishedFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private MediaRecordAdapter adapter;
    private List<MediaRecord> recordList = new ArrayList<>();
    private AppDatabase db;
    private final String status = "已看完";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_media_list, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        db = AppDatabase.getInstance(getContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MediaRecordAdapter(recordList);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener((position, record) -> {
            if (getActivity() != null) {
                ((MainActivity) getActivity()).goToDetail(record.getId());
            }
        });

        // 已完成页面也保留标记按钮（已置灰不可点，和适配器逻辑一致）
        adapter.setOnFinishClickListener((position, record) -> {
            if (getActivity() != null) {
                ((MainActivity) getActivity()).showFinishDialog(record);
            }
        });

        loadData();
        return view;
    }

    public void loadData() {
        if (getContext() == null || db == null) return;
        new Thread(() -> {
            MainActivity activity = (MainActivity) getActivity();
            if (activity == null) return;

            boolean categoryAll = "全部分类".equals(activity.getCurrentCategoryFilter());
            String keyword = activity.getSearchKeyword();

            List<MediaRecord> list;
            if (categoryAll && keyword.isEmpty()) {
                list = db.mediaDao().getRecordsByStatus(status);
            } else if (categoryAll) {
                list = db.mediaDao().getRecordsByStatusAndKeyword(status, keyword);
            } else if (keyword.isEmpty()) {
                list = db.mediaDao().getRecordsByStatusAndCategory(status, activity.getCurrentCategoryFilter());
            } else {
                list = db.mediaDao().getFilteredRecords(false, status, false, activity.getCurrentCategoryFilter(), keyword);
            }

            requireActivity().runOnUiThread(() -> {
                recordList = list;
                adapter.setData(list);
                tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                recyclerView.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
            });
        }).start();
    }

    public MediaRecordAdapter getAdapter() {
        return adapter;
    }

    public List<MediaRecord> getCurrentList() {
        return recordList;
    }
}
