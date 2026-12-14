package com.example.mediadiary;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditActivity extends AppCompatActivity {

    private EditText etTitle, etWishReason;
    private Spinner spCategory, spSource, spStatus;
    private Button btnSave;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        // 初始化控件
        etTitle = findViewById(R.id.etTitle);
        etWishReason = findViewById(R.id.etWishReason);
        spCategory = findViewById(R.id.spCategory);
        spSource = findViewById(R.id.spSource);
        spStatus = findViewById(R.id.spStatus);
        btnSave = findViewById(R.id.btnSave);

        db = AppDatabase.getInstance(this);

        // 初始化三个下拉框
        initSpinners();

        // 状态联动：选中"想看"才显示契机输入框
        spStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String status = parent.getItemAtPosition(position).toString();
                if ("想看".equals(status)) {
                    etWishReason.setVisibility(View.VISIBLE);
                } else {
                    etWishReason.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 保存按钮点击
        btnSave.setOnClickListener(v -> saveRecord());
    }

    private void initSpinners() {
        // 分类
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.category_array, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        // 来源
        ArrayAdapter<CharSequence> sourceAdapter = ArrayAdapter.createFromResource(this,
                R.array.source_array, android.R.layout.simple_spinner_item);
        sourceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSource.setAdapter(sourceAdapter);

        // 状态
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(statusAdapter);
        // 默认选中"想看"
        spStatus.setSelection(0);
    }

    private void saveRecord() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "请输入名称", Toast.LENGTH_SHORT).show();
            return;
        }

        String category = spCategory.getSelectedItem().toString();
        String source = spSource.getSelectedItem().toString();
        String status = spStatus.getSelectedItem().toString();
        String wishReason = etWishReason.getText().toString().trim();

        MediaRecord record = new MediaRecord();
        record.setTitle(title);
        record.setCategory(category);
        record.setSource(source);
        record.setStatus(status);
        record.setWishReason(wishReason);

        // Room 必须在子线程操作
        new Thread(() -> {
            db.mediaDao().insert(record);
            runOnUiThread(() -> {
                Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
                finish(); // 关闭页面回到首页
            });
        }).start();
    }
}
