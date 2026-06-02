# 数据模型说明

## 1. ExpenseRecord 账单

账单表示一笔支出。

主要字段：

- `amountCents`：金额，单位是“分”。例如 25.50 元保存为 2550，避免小数误差。
- `merchantName`：商家名称，例如“星巴克”。
- `paidAtMillis`：付款时间，保存为毫秒时间戳。
- `paymentMethod`：付款方式，例如支付宝、微信、现金。
- `ledgerBookId`：所属账本。
- `categoryId`：所属分类，可以为空。
- `note`：备注。
- `sourceType`：来源，V1 固定为 `MANUAL`。
- `status`：`CONFIRMED` 或 `PENDING_CATEGORY`。

## 2. LedgerBook 账本

账本用于区分不同场景，例如生活账本、旅行账本、公司账本。V1 首次启动默认创建“生活账本”。

## 3. Category 分类

分类支持一级和二级：

- 一级：餐饮、交通、娱乐、住宿、学习
- 二级：咖啡、快餐、打车、电影等

`parentId` 为空表示一级分类；不为空表示二级分类。

## 4. CategoryRule 自动分类规则

规则用于根据商家名称自动分类。

规则字段：

- `matchField`：匹配内容，`NOTE` 表示备注，`MERCHANT` 表示商户。
- `matchType`：`EQUALS` 表示完全相等，`CONTAINS` 表示包含关键词。
- `keyword`：匹配关键词。
- `categoryId`：命中后归入的分类。
- `ledgerBookId`：规则适用账本。
- `enabled`：是否启用。

## 5. 自动分类流程

1. 用户新增账单。
2. 如果用户已经选择分类，直接保存为已确认。
3. 如果用户选择“自动判断 / 待分类”，系统读取当前账本下启用的规则。
4. 如果备注不为空，先匹配备注规则。
5. 备注规则未命中时，再匹配商户规则。
6. 每一类规则内部先匹配完全相等，再匹配包含关键词。
7. 命中规则则自动分类。
8. 没有命中则保存为待分类。
