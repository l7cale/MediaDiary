package com.example.mediadiary;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddEditActivity extends AppCompatActivity {

    private EditText etTitle, etWishReason;
    private Spinner spCategory, spSource, spStatus;
    private Button btnSave, btnPickImage;
    private ImageView ivImage;
    private AppDatabase db;
    private String currentImagePath = "";

    private int recordId = -1;
    private boolean isEditMode = false;
    private MediaRecord editRecord;
    private CategoryManager categoryManager;
    private ArrayAdapter<String> categoryAdapter;

    public static final String EXTRA_RECORD_ID = "record_id";
    private static final int REQUEST_PERMISSION = 1001;
    private static final int REQUEST_PICK_IMAGE = 1002;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        etTitle = findViewById(R.id.etTitle);
        etWishReason = findViewById(R.id.etWishReason);
        spCategory = findViewById(R.id.spCategory);
        spSource = findViewById(R.id.spSource);
        spStatus = findViewById(R.id.spStatus);
        btnSave = findViewById(R.id.btnSave);
        btnPickImage = findViewById(R.id.btnPickImage);
        ivImage = findViewById(R.id.ivImage);

        db = AppDatabase.getInstance(this);
        categoryManager = new CategoryManager(this);
        initSpinners();

        // 判断是否为编辑模式
        recordId = getIntent().getIntExtra(EXTRA_RECORD_ID, -1);
        isEditMode = recordId != -1;
        if (isEditMode) {
            setTitle("编辑记录");
            spStatus.setEnabled(false); // 新增这一行：编辑模式禁用状态选择
            loadRecordData();
        } else {
            setTitle("新增记录");
            spStatus.setEnabled(true); // 新增模式保持可选择
        }

        spStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String status = parent.getItemAtPosition(position).toString();
                etWishReason.setVisibility("想看".equals(status) ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnPickImage.setOnClickListener(v -> checkPermissionAndPickImage());
        btnSave.setOnClickListener(v -> saveRecord());
    }

    private void loadRecordData() {
        new Thread(() -> {
            editRecord = db.mediaDao().getRecordById(recordId);
            runOnUiThread(() -> {
                if (editRecord == null) {
                    Toast.makeText(this, "记录不存在", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                etTitle.setText(editRecord.getTitle());
                currentImagePath = editRecord.getImagePath() == null ? "" : editRecord.getImagePath();

                // 回显图片
                if (!currentImagePath.isEmpty()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(currentImagePath);
                    if (bitmap != null) {
                        ivImage.setImageBitmap(bitmap);
                    }
                }

                // 回显下拉框选中项
                // 分类回显
                List<String> categoryList = categoryManager.getCategoryList();
                int categoryIndex = categoryList.indexOf(editRecord.getCategory());
                if (categoryIndex >= 0) {
                    spCategory.setSelection(categoryIndex);
                }
                setSpinnerSelection(spSource, R.array.source_array, editRecord.getSource());
                setSpinnerSelection(spStatus, R.array.status_array, editRecord.getStatus());

                etWishReason.setText(editRecord.getWishReason());
            });
        }).start();
    }

    private void setSpinnerSelection(Spinner spinner, int arrayResId, String value) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                arrayResId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void initSpinners() {
        // 分类：改为从自定义分类管理器动态加载
        List<String> categoryList = categoryManager.getCategoryList();
        categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryManager.getCategoryList());
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        ArrayAdapter<CharSequence> sourceAdapter = ArrayAdapter.createFromResource(this,
                R.array.source_array, android.R.layout.simple_spinner_item);
        sourceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSource.setAdapter(sourceAdapter);

        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(statusAdapter);
        if (!isEditMode) {
            spStatus.setSelection(0);
        }
    }

    private void checkPermissionAndPickImage() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, REQUEST_PERMISSION);
        } else {
            openGallery();
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "请授予相册权限以选择图片", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                currentImagePath = copyImageToPrivateDir(imageUri);
                if (!currentImagePath.isEmpty()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(currentImagePath);
                    ivImage.setImageBitmap(bitmap);
                } else {
                    Toast.makeText(this, "图片加载失败", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private String copyImageToPrivateDir(Uri uri) {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "IMG_" + timeStamp + ".jpg";
            File destFile = new File(getFilesDir(), fileName);

            InputStream inputStream = getContentResolver().openInputStream(uri);
            FileOutputStream outputStream = new FileOutputStream(destFile);

            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, len);
            }
            inputStream.close();
            outputStream.close();
            return destFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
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

        new Thread(() -> {
            if (isEditMode) {
                // 编辑模式：更新
                editRecord.setTitle(title);
                editRecord.setCategory(category);
                editRecord.setSource(source);
                editRecord.setStatus(status);
                editRecord.setWishReason(wishReason);
                editRecord.setImagePath(currentImagePath);
                db.mediaDao().update(editRecord);
            } else {
                // 新增模式：插入
                MediaRecord record = new MediaRecord();
                record.setTitle(title);
                record.setCategory(category);
                record.setSource(source);
                record.setStatus(status);
                record.setWishReason(wishReason);
                record.setImagePath(currentImagePath);
                db.mediaDao().insert(record);
            }

            runOnUiThread(() -> {
                Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            });
        }).start();
    }
    @Override
    protected void onResume() {
        super.onResume();
        refreshCategorySpinner();
    }

    private void refreshCategorySpinner() {
        // 加载最新分类列表
        List<String> newCategoryList = categoryManager.getCategoryList();
        categoryAdapter.clear();
        categoryAdapter.addAll(newCategoryList);
        categoryAdapter.notifyDataSetChanged();

        // 编辑模式：刷新后重新选中原来的分类
        if (isEditMode && editRecord != null) {
            String currentCategory = editRecord.getCategory();
            int position = newCategoryList.indexOf(currentCategory);
            if (position >= 0) {
                spCategory.setSelection(position);
            }
        }
    }
}
