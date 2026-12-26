package com.example.mediadiary;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private TextView tvClearHistory;
    private TextView tvEmpty;
    private MediaRecordAdapter adapter;
    private List<MediaRecord> recordList = new ArrayList<>();
    private HistoryDBHelper dbHelper;
    private AppDatabase mainDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        rvHistory = findViewById(R.id.rvHistory);
        tvClearHistory = findViewById(R.id.tvClearHistory);
        tvEmpty = findViewById(R.id.tvEmpty);
        dbHelper = new HistoryDBHelper(this);
        mainDb = AppDatabase.getInstance(this);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MediaRecordAdapter(new ArrayList<>());
        rvHistory.setAdapter(adapter);

        // 列表点击跳详情
        adapter.setOnItemClickListener((position, record) -> {
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_RECORD_ID, record.getId());
            startActivity(intent);
        });

        // 清空历史
        tvClearHistory.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("确认清空")
                    .setMessage("清空后所有浏览历史将消失，确定吗？")
                    .setPositiveButton("清空", (dialog, which) -> {
                        new Thread(() -> {
                            SQLiteDatabase db = dbHelper.getWritableDatabase();
                            db.delete(HistoryDBHelper.TABLE_NAME, null, null);
                            db.close();
                            runOnUiThread(() -> {
                                recordList.clear();
                                adapter.setData(recordList);
                                tvEmpty.setVisibility(View.VISIBLE);
                                rvHistory.setVisibility(View.GONE);
                                Toast.makeText(this, "已清空历史", Toast.LENGTH_SHORT).show();
                            });
                        }).start();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        loadHistoryData();
    }

    private void loadHistoryData() {
        new Thread(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            List<Integer> idList = new ArrayList<>();

            android.database.Cursor cursor = db.query(HistoryDBHelper.TABLE_NAME,
                    new String[]{"record_id"},
                    null, null, null, null, "id DESC");

            while (cursor.moveToNext()) {
                int recordId = cursor.getInt(0);
                idList.add(recordId);
            }
            cursor.close();
            db.close();

            List<MediaRecord> result = new ArrayList<>();
            for (int id : idList) {
                MediaRecord record = mainDb.mediaDao().getRecordById(id);
                if (record != null) {
                    result.add(record);
                }
            }

            runOnUiThread(() -> {
                recordList = result;
                adapter.setData(result);
                if (result.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rvHistory.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    rvHistory.setVisibility(View.VISIBLE);
                }
            });
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistoryData(); // 每次回到页面刷新历史
    }
}