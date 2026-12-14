package com.example.mediadiary;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MediaRecordAdapter(recordList);
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getInstance(this);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            startActivity(intent);
        });

        // 标记看完按钮点击事件
        adapter.setOnFinishClickListener((position, record) -> showFinishDialog(record));
    }

    @Override
    protected void onResume() {
        super.onResume();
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

    // 弹出看完随记填写弹窗
    private void showFinishDialog(MediaRecord record) {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_finish_note, null);
        EditText etPlace = dialogView.findViewById(R.id.etPlace);
        EditText etCompanion = dialogView.findViewById(R.id.etCompanion);
        EditText etFeeling = dialogView.findViewById(R.id.etFeeling);

        new AlertDialog.Builder(this)
                .setTitle("标记为已看完")
                .setView(dialogView)
                .setPositiveButton("保存", (dialog, which) -> {
                    String place = etPlace.getText().toString().trim();
                    String companion = etCompanion.getText().toString().trim();
                    String feeling = etFeeling.getText().toString().trim();

                    // 自动生成当前时间
                    String finishTime = new SimpleDateFormat("yyyy-MM-dd HH:mm",
                            Locale.getDefault()).format(new Date());

                    // 更新记录
                    record.setStatus("已看完");
                    record.setFinishTime(finishTime);
                    record.setPlace(place);
                    record.setCompanion(companion);
                    record.setFeeling(feeling);

                    new Thread(() -> {
                        db.mediaDao().update(record);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "已标记完成", Toast.LENGTH_SHORT).show();
                            loadData();
                        });
                    }).start();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
