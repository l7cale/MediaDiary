package com.example.mediadiary;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private AppDatabase db;
    private MediaRecordAdapter adapter;
    private List<MediaRecord> recordList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);

        // 初始化列表
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MediaRecordAdapter(recordList);
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getInstance(this);

        // 点击加号跳新增页
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 每次回到页面都刷新列表
        loadData();
    }

    private void loadData() {
        new Thread(() -> {
            List<MediaRecord> list = db.mediaDao().getAllRecords();
            runOnUiThread(() -> {
                recordList = list;
                adapter.setData(list);
            });
        }).start();
    }
}
