# Android 新手说明

## 1. Android 项目结构

本项目核心目录是 `app/src/main`：

- `AndroidManifest.xml`：声明 App 信息和入口 Activity。
- `java/com/smartledger/app`：Java 源代码。
- `res/layout`：XML 界面布局。
- `res/values`：颜色、字符串、主题等资源。

## 2. Activity 是什么

Activity 可以理解为 Android App 的一个屏幕。V1 使用一个 `MainActivity`，在这个屏幕里通过顶部按钮切换账单、新增、分类、规则、统计等视图。

这样做的优点是结构简单，适合第一版学习。后续项目变大后，可以拆成多个 Activity 或 Fragment。

## 3. XML 布局和 ViewBinding

`activity_main.xml` 定义屏幕的基础结构。ViewBinding 会根据 XML 自动生成 `ActivityMainBinding`，让 Java 代码可以直接访问布局里的控件，减少手写 ID 查找。

## 4. Room 数据库

Room 是 Android 官方数据库库。它把 Java 类和 SQLite 表联系起来：

- Entity：表示数据库表。
- DAO：表示数据库操作方法。
- Database：把所有表和 DAO 组合起来。

例如 `ExpenseRecord` 是账单表，`ExpenseDao` 是账单操作接口。

## 5. Repository 是什么

Repository 是数据仓库层。界面不直接操作数据库，而是调用 Repository。这样以后如果数据库、云同步或导入功能改变，界面代码不需要大改。

## 6. 当前 V1 界面结构

V1 使用一个 `MainActivity` 管理多个视图：

- 账单：查看、编辑、删除账单。
- 新增：填写账单表单。
- 分类：管理账本和分类。
- 规则：管理商家自动分类规则。
- 统计：查看周、月、年统计。

这种方式不是大型项目的最终形态，但适合第一版学习：你可以先看懂一个入口文件里完整功能如何串起来，再逐步学习拆分 Activity、Fragment 或 ViewModel。

## 7. 自定义 View 是什么

V1.1 的统计柱状图使用 `StackedBarChartView` 绘制。它不是 XML 里现成的控件，而是继承 Android 的 `View`，在 `onDraw` 方法里用 Canvas 画线、文字和柱子。

这样做的好处是第一版不用额外引入图表库，也能先实现“不同时间段 + 不同分类颜色”的统计效果。
