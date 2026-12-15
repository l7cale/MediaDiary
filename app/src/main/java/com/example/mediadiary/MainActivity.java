package com.example.mediadiary;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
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
    private TextView tvEmpty;
    private Spinner spFilterStatus, spFilterCategory;
    private AppDatabase db;
    private MediaRecordAdapter adapter;
    private List<MediaRecord> recordList = new ArrayList<>();

    private String currentStatusFilter = "全部状态";
    private String currentCategoryFilter = "全部分类";

    private EditText etSearch;
    private String searchKeyword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        tvEmpty = findViewById(R.id.tvEmpty);
        spFilterStatus = findViewById(R.id.spFilterStatus);
        spFilterCategory = findViewById(R.id.spFilterCategory);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MediaRecordAdapter(recordList);
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getInstance(this);

        etSearch = findViewById(R.id.etSearch);
        // 输入文字实时搜索
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchKeyword = s.toString().trim();
                loadData();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });


        initFilterSpinners();

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            startActivity(intent);
        });

        // 标记看完按钮点击
        adapter.setOnFinishClickListener((position, record) -> showFinishDialog(record));

        // 条目点击跳详情
        adapter.setOnItemClickListener((position, record) -> {
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_RECORD_ID, record.getId());
            startActivity(intent);
        });
    }

    private void initFilterSpinners() {
        // 状态筛选
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterStatus.setAdapter(statusAdapter);

        // 分类筛选
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_category_array, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterCategory.setAdapter(categoryAdapter);

        // 状态筛选监听
        spFilterStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentStatusFilter = parent.getItemAtPosition(position).toString();
                loadData();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 分类筛选监听
        spFilterCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategoryFilter = parent.getItemAtPosition(position).toString();
                loadData();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        new Thread(() -> {
            boolean statusAll = "全部状态".equals(currentStatusFilter);
            boolean categoryAll = "全部分类".equals(currentCategoryFilter);

            List<MediaRecord> list = db.mediaDao().getFilteredRecords(
                    statusAll, currentStatusFilter,
                    categoryAll, currentCategoryFilter,
                    searchKeyword
            );

            runOnUiThread(() -> {
                recordList = list;
                adapter.setData(list);
                tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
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
