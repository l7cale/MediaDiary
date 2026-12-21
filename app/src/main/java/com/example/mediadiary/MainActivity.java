package com.example.mediadiary;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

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

        // 初始化分页
        pagerAdapter = new ViewPagerAdapter(this);
        viewPager2.setAdapter(pagerAdapter);

        // 绑定 Tab 和 ViewPager
        new TabLayoutMediator(tabLayout, viewPager2, (tab, position) -> {
            tab.setText(pagerAdapter.getPageTitle(position));
        }).attach();

        initCategorySpinner();
        initSearchListener();

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            startActivityForResult(intent, 1001);
        });
    }

    private void initCategorySpinner() {
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_category_array, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterCategory.setAdapter(categoryAdapter);

        spFilterCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategoryFilter = parent.getItemAtPosition(position).toString();
                refreshCurrentFragment();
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
                refreshCurrentFragment();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // 刷新当前显示的页面
    private void refreshCurrentFragment() {
        int current = viewPager2.getCurrentItem();
        Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + current);
        if (fragment instanceof WishFragment) {
            ((WishFragment) fragment).loadData();
        } else if (fragment instanceof WatchingFragment) {
            ((WatchingFragment) fragment).loadData();
        } else if (fragment instanceof FinishedFragment) {
            ((FinishedFragment) fragment).loadData();
        }
    }

    // 跳转到详情页
    public void goToDetail(int recordId) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_RECORD_ID, recordId);
        startActivityForResult(intent, 1002);
    }

    // 标记已看完弹窗（你原来的逻辑移到这里）
    public void showFinishDialog(MediaRecord record) {
        // 粘贴你之前写好的弹窗代码
        // 保存完成后调用 refreshCurrentFragment() 刷新
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // 新增/编辑/删除返回后刷新
        if (resultCode == RESULT_OK) {
            refreshCurrentFragment();
        }
    }
}