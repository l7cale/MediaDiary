package com.example.mediadiary;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CategoryManager {

    private static final String SP_NAME = "category_sp";
    private static final String KEY_CATEGORY_LIST = "category_list";
    private static final String DEFAULT_CATEGORIES = "电影,电视剧,动漫,书籍";

    private SharedPreferences sp;

    public CategoryManager(Context context) {
        sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        // 首次启动初始化默认分类
        if (!sp.contains(KEY_CATEGORY_LIST)) {
            sp.edit().putString(KEY_CATEGORY_LIST, DEFAULT_CATEGORIES).apply();
        }
    }

    // 获取所有分类
    public List<String> getCategoryList() {
        String data = sp.getString(KEY_CATEGORY_LIST, DEFAULT_CATEGORIES);
        return new ArrayList<>(Arrays.asList(data.split(",")));
    }

    // 新增分类
    public boolean addCategory(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        List<String> list = getCategoryList();
        if (list.contains(name.trim())) return false; // 去重
        list.add(name.trim());
        saveList(list);
        return true;
    }

    // 删除分类
    public void deleteCategory(String name) {
        List<String> list = getCategoryList();
        list.remove(name);
        saveList(list);
    }

    // 保存到本地
    private void saveList(List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i != list.size() - 1) sb.append(",");
        }
        sp.edit().putString(KEY_CATEGORY_LIST, sb.toString()).apply();
    }
}
