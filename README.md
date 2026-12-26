# 影音阅读手账
一款 Android 原生开发的个人影音书籍记录管理应用，支持按状态分类管理、星级评分、记录置顶、自定义分类、浏览历史、批量操作等功能。

## 功能清单
### 核心功能
-  首页三标签分页（想看 / 在看 / 已看完），左右滑动切换
-  新增记录：支持填写标题、分类、来源、状态、种草原因、本地配图
-  标记已看完：弹窗填写评分、随记，自动记录完成时间，全流程状态流转
-  星级评分：支持半星打分，列表、详情页统一黄色主题样式
-  记录置顶：置顶记录在所有列表中优先排序
-  分类自定义：支持新增 / 删除分类，全局筛选与新增页实时联动
-  浏览历史：原生 SQLite 实现，自动记录浏览轨迹，支持一键清空
-  全局搜索：按标题关键词实时过滤当前分类下的记录
-  分类筛选：按分类维度筛选对应状态的记录
-  详情页：查看完整信息，支持编辑、删除、置顶切换
-  批量操作：长按条目进入多选模式，支持批量置顶、批量删除、全选
-  页面跳转统一使用 ActivityResult 回传刷新，数据实时同步

### 交互体验
- 全局浅色状态栏，深色文字清晰可见
- 所有页面统一空状态提示，无空白页面
- 所有删除、清空操作均带二次确认，防止误操作
- Material Design 统一设计语言，配色与样式全局复用

## 技术栈
- **开发语言**：Java
- **开发工具**：Android Studio
- **最低兼容**：API 23 (Android 6.0)
- **架构模式**：单 Activity + 多 Fragment，ViewPager2 + TabLayout 分页
- **数据存储**：
   - Room 框架：主业务数据持久化，多条件联合查询
   - 原生 SQLiteOpenHelper：浏览历史独立数据库
   - SharedPreferences：自定义分类轻量持久化
- **UI 组件**：Material Design 组件库、RecyclerView、CardView
- **工程规范**：Git 规范化提交、模块化分层、README 文档化

## 项目结构
```
com.example.mediadiary
├── MediaRecord              主记录实体类
├── MediaRecordAdapter       记录列表适配器
├── CategoryAdapter          分类列表适配器
├── AppDatabase              Room 主数据库
├── MediaDao                 主数据访问接口
├── HistoryDBHelper          原生浏览历史数据库
├── CategoryManager          分类管理工具类
├── MainActivity             首页（Tab + 分页 + 批量操作）
├── AddEditActivity          新增 / 编辑记录页
├── DetailActivity           详情页
├── HistoryActivity          浏览历史页
├── CategoryManagerActivity  分类管理页
├── WishFragment             「想看」分页
├── WatchingFragment         「在看」分页
├── FinishedFragment         「已看完」分页
└── ViewPagerAdapter         分页适配器
```
## 运行说明
1.  使用 Android Studio 打开项目
2.  连接 Android 手机或启动模拟器
3.  点击运行按钮即可安装启动
4.  首次启动自动初始化数据库表结构和默认分类
