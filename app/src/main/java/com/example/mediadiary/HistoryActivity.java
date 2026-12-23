package com.example.mediadiary;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private MediaRecordAdapter adapter;
    private List<MediaRecord> recordList = new ArrayList<>();
    private HistoryDBHelper dbHelper;
    private AppDatabase mainDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        getWindow().setStatusBarColor(getResources().getColor(R.color.bg_page));
        rvHistory = findViewById(R.id.rvHistory);
        dbHelper = new HistoryDBHelper(this);
        mainDb = AppDatabase.getInstance(this);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MediaRecordAdapter(new ArrayList<>());
        rvHistory.setAdapter(adapter);

        loadHistoryData();
    }

    private void loadHistoryData() {
        new Thread(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            List<Integer> idList = new ArrayList<>();

            // 原生查询：按时间倒序取所有浏览过的记录id
            Cursor cursor = db.query(HistoryDBHelper.TABLE_NAME,
                    new String[]{"record_id"},
                    null, null, null, null, "id DESC");

            while (cursor.moveToNext()) {
                int recordId = cursor.getInt(0);
                idList.add(recordId);
            }
            cursor.close();
            db.close();

            // 根据 id 去主库查完整记录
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
            });
        }).start();
    }
}
