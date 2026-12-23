package com.example.mediadiary;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.widget.RatingBar;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private ImageView ivDetailImage;
    private TextView tvTitle, tvCategory, tvStatus, tvSource;
    private TextView tvWishReason, tvFinishTime, tvPlace, tvCompanion, tvFeeling;
    private Button btnEdit, btnDelete;
    private AppDatabase db;
    private int recordId;
    private MediaRecord currentRecord;
    private LinearLayout layoutRating;
    private RatingBar ratingBarDetail;
    private Switch switchTop;
    private HistoryDBHelper historyDbHelper;

    public static final String EXTRA_RECORD_ID = "record_id";
    private static final int REQUEST_EDIT = 2001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        initViews();
        db = AppDatabase.getInstance(this);
        recordId = getIntent().getIntExtra(EXTRA_RECORD_ID, -1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecordDetail();
    }

    private void initViews() {
        ivDetailImage = findViewById(R.id.ivDetailImage);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvStatus = findViewById(R.id.tvDetailStatus);
        tvSource = findViewById(R.id.tvDetailSource);
        tvWishReason = findViewById(R.id.tvWishReason);
        tvFinishTime = findViewById(R.id.tvFinishTime);
        tvPlace = findViewById(R.id.tvPlace);
        tvCompanion = findViewById(R.id.tvCompanion);
        tvFeeling = findViewById(R.id.tvFeeling);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        layoutRating = findViewById(R.id.layoutRating);
        ratingBarDetail = findViewById(R.id.ratingBarDetail);
        switchTop = findViewById(R.id.switchTop);
        historyDbHelper = new HistoryDBHelper(this);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DetailActivity.this, AddEditActivity.class);
            intent.putExtra(AddEditActivity.EXTRA_RECORD_ID, recordId);
            startActivityForResult(intent, REQUEST_EDIT);
        });

        btnDelete.setOnClickListener(v -> showDeleteConfirm());

        switchTop.setOnCheckedChangeListener((buttonView, isChecked) -> {
            new Thread(() -> {
                currentRecord.setTop(isChecked);
                db.mediaDao().update(currentRecord);
                runOnUiThread(() -> {
                    setResult(RESULT_OK);
                    Toast.makeText(DetailActivity.this, isChecked ? "已置顶" : "已取消置顶", Toast.LENGTH_SHORT).show();
                });
            }).start();
        });
    }

    private void loadRecordDetail() {
        new Thread(() -> {
            currentRecord = db.mediaDao().getRecordById(recordId);
            runOnUiThread(this::bindData);
        }).start();
    }


    private void bindData() {
        if (currentRecord == null) {
            Toast.makeText(this, "记录不存在", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
            return;
        }

        saveBrowseHistory();

        tvTitle.setText(currentRecord.getTitle());
        tvCategory.setText(currentRecord.getCategory());
        tvStatus.setText(currentRecord.getStatus());
        tvSource.setText("来源：" + currentRecord.getSource());
        // 置顶开关状态
        switchTop.setChecked(currentRecord.isTop());

        // 图片
        String imagePath = currentRecord.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            if (bitmap != null) {
                ivDetailImage.setImageBitmap(bitmap);
            }
        }

        // 想看契机
        if (currentRecord.getWishReason() != null && !currentRecord.getWishReason().isEmpty()) {
            tvWishReason.setText("种草契机：" + currentRecord.getWishReason());
            tvWishReason.setVisibility(View.VISIBLE);
        } else {
            tvWishReason.setVisibility(View.GONE);
        }

        // 已看完信息
        if ("已看完".equals(currentRecord.getStatus())) {
            // 显示评分
            layoutRating.setVisibility(View.VISIBLE);
            ratingBarDetail.setRating(currentRecord.getRating());

            setTextIfNotEmpty(tvFinishTime, "完成时间：" + currentRecord.getFinishTime());
            setTextIfNotEmpty(tvPlace, "地点：" + currentRecord.getPlace());
            setTextIfNotEmpty(tvCompanion, "同行人：" + currentRecord.getCompanion());
            setTextIfNotEmpty(tvFeeling, "随记：" + currentRecord.getFeeling());
        } else {
            // 非已看完隐藏评分和完成信息
            layoutRating.setVisibility(View.GONE);

            tvFinishTime.setVisibility(View.GONE);
            tvPlace.setVisibility(View.GONE);
            tvCompanion.setVisibility(View.GONE);
            tvFeeling.setVisibility(View.GONE);
        }
    }

    private void setTextIfNotEmpty(TextView tv, String text) {
        if (text != null && !text.replace("：", "").isEmpty()) {
            tv.setText(text);
            tv.setVisibility(View.VISIBLE);
        } else {
            tv.setVisibility(View.GONE);
        }
    }

    private void showDeleteConfirm() {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("删除后无法恢复，确定要删除这条记录吗？")
                .setPositiveButton("删除", (dialog, which) -> deleteRecord())
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteRecord() {
        new Thread(() -> {
            db.mediaDao().delete(currentRecord);
            runOnUiThread(() -> {
                Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            });
        }).start();
    }

    private void saveBrowseHistory() {
        new Thread(() -> {
            // 获取当前时间
            String currentTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                    .format(new java.util.Date());

            SQLiteDatabase dbHistory = historyDbHelper.getWritableDatabase();
            android.content.ContentValues values = new android.content.ContentValues();
            values.put("record_id", recordId);
            values.put("browse_time", currentTime);

            // 先删除旧记录，同一条只保留最新一次
            dbHistory.delete(HistoryDBHelper.TABLE_NAME, "record_id=?", new String[]{String.valueOf(recordId)});
            dbHistory.insert(HistoryDBHelper.TABLE_NAME, null, values);
            dbHistory.close();
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // 编辑页保存成功返回
        if (requestCode == REQUEST_EDIT && resultCode == RESULT_OK) {
            // 刷新当前详情页数据
            loadRecordDetail();
            // 把结果继续回传给首页，让首页列表同步刷新
            setResult(RESULT_OK);
        }
    }
}
