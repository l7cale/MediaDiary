package com.example.mediadiary;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.HashSet;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private EditText etSearch;
    private Spinner spFilterCategory;
    private TabLayout tabLayout;
    private ViewPager2 viewPager2;
    private FloatingActionButton fabAdd;
    private ViewPagerAdapter pagerAdapter;

    private String currentCategoryFilter = "全部分类";
    private String searchKeyword = "";
    private AppDatabase db;
    private Button btnHistory;
    private CategoryManager categoryManager;
    private TextView tvManageCategory;

    // 批量多选相关
    private View layoutBatchBar;
    private TextView tvCancelBatch, tvBatchCount, tvSelectAll, tvBatchTop, tvBatchDelete;
    private boolean isBatchMode = false;

    // 给 Fragment 调用的公共方法
    public String getCurrentCategoryFilter() { return currentCategoryFilter; }
    public String getSearchKeyword() { return searchKeyword; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearch = findViewById(R.id.etSearch);
        spFilterCategory = findViewById(R.id.spFilterCategory);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager2 = findViewById(R.id.viewPager2);
        fabAdd = findViewById(R.id.fabAdd);
        btnHistory = findViewById(R.id.btnHistory);
        tvManageCategory = findViewById(R.id.tvManageCategory);

        // 批量操作栏绑定
        layoutBatchBar = findViewById(R.id.layoutBatchBar);
        tvCancelBatch = findViewById(R.id.tvCancelBatch);
        tvBatchCount = findViewById(R.id.tvBatchCount);
        tvSelectAll = findViewById(R.id.tvSelectAll);
        tvBatchTop = findViewById(R.id.tvBatchTop);
        tvBatchDelete = findViewById(R.id.tvBatchDelete);

        db = AppDatabase.getInstance(this);
        categoryManager = new CategoryManager(this);

        // 初始化分页
        pagerAdapter = new ViewPagerAdapter(this);
        viewPager2.setAdapter(pagerAdapter);

        // 绑定 Tab 和 ViewPager
        new TabLayoutMediator(tabLayout, viewPager2, (tab, position) -> {
            tab.setText(pagerAdapter.getPageTitle(position));
        }).attach();

        initCategorySpinner();
        initSearchListener();
        initBatchButtonClick();

        // 历史按钮点击事件
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            startActivityForResult(intent, 1001);
        });

        tvManageCategory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CategoryManagerActivity.class);
            startActivityForResult(intent, 1003);
        });

        // 页面切换时，若在多选模式则退出
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (isBatchMode) {
                    exitBatchMode();
                }
            }
        });

        // 新版返回键拦截
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isBatchMode) {
                    exitBatchMode();
                } else {
                    finish();
                }
            }
        });
    }

    // 批量操作按钮点击事件
    private void initBatchButtonClick() {
        // 取消多选
        tvCancelBatch.setOnClickListener(v -> exitBatchMode());

        // 全选
        tvSelectAll.setOnClickListener(v -> {
            MediaRecordAdapter adapter = getCurrentAdapter();
            List<MediaRecord> currentList = getCurrentFragmentList();
            if (adapter != null && currentList != null) {
                adapter.selectAll(currentList);
                updateBatchCount();
            }
        });

        // 批量置顶
        tvBatchTop.setOnClickListener(v -> {
            Set<Integer> ids = getCurrentAdapter().getSelectedIds();
            if (ids.isEmpty()) {
                Toast.makeText(this, "请先选择记录", Toast.LENGTH_SHORT).show();
                return;
            }
            new Thread(() -> {
                for (int id : ids) {
                    MediaRecord record = db.mediaDao().getRecordById(id);
                    if (record != null) {
                        record.setTop(true);
                        db.mediaDao().update(record);
                    }
                }
                runOnUiThread(() -> {
                    refreshAllFragments();
                    exitBatchMode();
                    Toast.makeText(this, "已置顶", Toast.LENGTH_SHORT).show();
                });
            }).start();
        });

        // 批量删除
        tvBatchDelete.setOnClickListener(v -> {
            Set<Integer> ids = getCurrentAdapter().getSelectedIds();
            if (ids.isEmpty()) {
                Toast.makeText(this, "请先选择记录", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("批量删除")
                    .setMessage("确定删除选中的 " + ids.size() + " 条记录吗？")
                    .setPositiveButton("删除", (dialog, which) -> {
                        new Thread(() -> {
                            for (int id : ids) {
                                MediaRecord record = db.mediaDao().getRecordById(id);
                                if (record != null) {
                                    db.mediaDao().delete(record);
                                }
                            }
                            runOnUiThread(() -> {
                                refreshAllFragments();
                                exitBatchMode();
                                Toast.makeText(this, "已批量删除", Toast.LENGTH_SHORT).show();
                            });
                        }).start();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
    }

    // 进入多选模式
    public void enterBatchMode() {
        isBatchMode = true;
        layoutBatchBar.setVisibility(View.VISIBLE);
        updateBatchCount();
        // 给所有Fragment开启多选模式
        for (int i = 0; i < pagerAdapter.getItemCount(); i++) {
            Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + i);
            if (fragment instanceof WishFragment) {
                ((WishFragment) fragment).getAdapter().setMultiSelectMode(true);
            } else if (fragment instanceof WatchingFragment) {
                ((WatchingFragment) fragment).getAdapter().setMultiSelectMode(true);
            } else if (fragment instanceof FinishedFragment) {
                ((FinishedFragment) fragment).getAdapter().setMultiSelectMode(true);
            }
        }
    }

    // 退出多选模式
    private void exitBatchMode() {
        isBatchMode = false;
        layoutBatchBar.setVisibility(View.GONE);
        for (int i = 0; i < pagerAdapter.getItemCount(); i++) {
            Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + i);
            if (fragment instanceof WishFragment) {
                ((WishFragment) fragment).getAdapter().setMultiSelectMode(false);
            } else if (fragment instanceof WatchingFragment) {
                ((WatchingFragment) fragment).getAdapter().setMultiSelectMode(false);
            } else if (fragment instanceof FinishedFragment) {
                ((FinishedFragment) fragment).getAdapter().setMultiSelectMode(false);
            }
        }
    }

    // 更新已选数量
    private void updateBatchCount() {
        int count = getCurrentAdapter().getSelectedIds().size();
        tvBatchCount.setText("已选 " + count + " 项");
    }

    // 获取当前页面的适配器
    private MediaRecordAdapter getCurrentAdapter() {
        int currentItem = viewPager2.getCurrentItem();
        Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
        if (fragment instanceof WishFragment) {
            return ((WishFragment) fragment).getAdapter();
        } else if (fragment instanceof WatchingFragment) {
            return ((WatchingFragment) fragment).getAdapter();
        } else if (fragment instanceof FinishedFragment) {
            return ((FinishedFragment) fragment).getAdapter();
        }
        return null;
    }

    // 获取当前页面的列表数据
    private List<MediaRecord> getCurrentFragmentList() {
        int currentItem = viewPager2.getCurrentItem();
        Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
        if (fragment instanceof WishFragment) {
            return ((WishFragment) fragment).getCurrentList();
        } else if (fragment instanceof WatchingFragment) {
            return ((WatchingFragment) fragment).getCurrentList();
        } else if (fragment instanceof FinishedFragment) {
            return ((FinishedFragment) fragment).getCurrentList();
        }
        return null;
    }

    private void initCategorySpinner() {
        List<String> categoryList = categoryManager.getCategoryList();
        // 开头加一个“全部分类”
        categoryList.add(0, "全部分类");

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryList);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterCategory.setAdapter(categoryAdapter);

        spFilterCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategoryFilter = parent.getItemAtPosition(position).toString();
                refreshAllFragments();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void initSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchKeyword = s.toString().trim();
                refreshAllFragments();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // 刷新当前显示的页面
    private void refreshAllFragments() {
        for (int i = 0; i < pagerAdapter.getItemCount(); i++) {
            Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + i);
            if (fragment instanceof WishFragment) {
                WishFragment frag = (WishFragment) fragment;
                frag.loadData();
                // 多选进入回调
                frag.getAdapter().setOnMultiSelectListener(this::enterBatchMode);
                // 新增：选中状态变化回调，实时更新顶部计数
                frag.getAdapter().setOnSelectChangeListener(this::updateBatchCount);
            } else if (fragment instanceof WatchingFragment) {
                WatchingFragment frag = (WatchingFragment) fragment;
                frag.loadData();
                frag.getAdapter().setOnMultiSelectListener(this::enterBatchMode);
                frag.getAdapter().setOnSelectChangeListener(this::updateBatchCount);
            } else if (fragment instanceof FinishedFragment) {
                FinishedFragment frag = (FinishedFragment) fragment;
                frag.loadData();
                frag.getAdapter().setOnMultiSelectListener(this::enterBatchMode);
                frag.getAdapter().setOnSelectChangeListener(this::updateBatchCount);
            }
        }
    }

    // 跳转到详情页
    public void goToDetail(int recordId) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_RECORD_ID, recordId);
        startActivityForResult(intent, 1002);
    }

    // 标记已看完弹窗
    public void showFinishDialog(MediaRecord record) {
        // 加载弹窗布局
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_finish_record, null);
        RatingBar ratingBar = dialogView.findViewById(R.id.ratingBar);

        new AlertDialog.Builder(this)
                .setTitle("标记为已看完")
                .setView(dialogView)
                .setPositiveButton("保存", (dialog, which) -> {
                    // 获取输入内容
                    String place = ((EditText) dialogView.findViewById(R.id.etPlace)).getText().toString().trim();
                    String companion = ((EditText) dialogView.findViewById(R.id.etCompanion)).getText().toString().trim();
                    String feeling = ((EditText) dialogView.findViewById(R.id.etFeeling)).getText().toString().trim();
                    float rating = ratingBar.getRating();

                    // 获取当前时间
                    String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

                    // 更新记录
                    new Thread(() -> {
                        record.setStatus("已看完");
                        record.setFinishTime(currentTime);
                        record.setPlace(place);
                        record.setCompanion(companion);
                        record.setFeeling(feeling);
                        record.setRating(rating);
                        db.mediaDao().update(record);

                        runOnUiThread(() -> {
                            Toast.makeText(this, "已标记完成", Toast.LENGTH_SHORT).show();
                            refreshAllFragments();
                        });
                    }).start();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            refreshAllFragments();
            // 刷新分类筛选选项
            initCategorySpinner();
            // 返回页面自动退出多选
            if (isBatchMode) {
                exitBatchMode();
            }
        }
    }
}