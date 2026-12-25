package com.example.mediadiary;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CategoryManagerActivity extends AppCompatActivity {

    private RecyclerView rvCategory;
    private TextView tvAdd;
    private CategoryAdapter adapter;
    private CategoryManager categoryManager;
    private List<String> categoryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_manager);

        categoryManager = new CategoryManager(this);
        rvCategory = findViewById(R.id.rvCategory);
        tvAdd = findViewById(R.id.tvAddCategory);

        rvCategory.setLayoutManager(new LinearLayoutManager(this));
        refreshList();

        // 新增分类
        tvAdd.setOnClickListener(v -> showAddDialog());
    }

    private void refreshList() {
        categoryList = categoryManager.getCategoryList();
        adapter = new CategoryAdapter(categoryList);
        rvCategory.setAdapter(adapter);

        adapter.setOnDeleteListener(category -> {
            new AlertDialog.Builder(this)
                    .setTitle("删除分类")
                    .setMessage("删除后，已有该分类的记录将保留原分类名称，确定删除？")
                    .setPositiveButton("删除", (dialog, which) -> {
                        categoryManager.deleteCategory(category);
                        refreshList();
                        setResult(RESULT_OK); // 通知首页刷新筛选
                        Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
    }

    private void showAddDialog() {
        EditText etInput = new EditText(this);
        etInput.setHint("请输入分类名称");
        etInput.setPadding(48, 24, 48, 24);

        new AlertDialog.Builder(this)
                .setTitle("新增分类")
                .setView(etInput)
                .setPositiveButton("确定", (dialog, which) -> {
                    String name = etInput.getText().toString().trim();
                    boolean success = categoryManager.addCategory(name);
                    if (success) {
                        refreshList();
                        setResult(RESULT_OK);
                        Toast.makeText(this, "添加成功", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "分类不能为空或重复", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
}