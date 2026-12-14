package com.example.mediadiary;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);

        // 初始化 RecyclerView 布局
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 初始化数据库
        db = AppDatabase.getInstance(this);

        // 点击加号跳转到新增页面 (目前还没建，先留个坑)
        fabAdd.setOnClickListener(v -> {
            // Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            // startActivity(intent);
        });
    }
}