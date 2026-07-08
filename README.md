[Uploading README.md…]()
# 在线记账系统

基于 Java Swing + MySQL 的桌面记账系统，支持用户注册审核、收支记录管理、分类管理、统计查询与 CSV 导出。

## 技术栈

- Java 8（Swing GUI）
- MySQL 8.x
- mysql-connector-java 8.0.33

## 功能模块

### 管理员
- 待审核用户审批（批准 / 拒绝）
- 用户管理（停用 / 启用）

### 普通用户
- 收入管理：增删改查 + 多条件查询（类型 / 日期区间 / 金额区间），表底自动合计
- 支出管理：增删改查 + 多条件查询，表底自动合计
- 收入类型 / 支出类型管理：增删改查
- 统计报表：按时间（天/月/年）、按类型统计收入与支出
- 数据导出：收入、支出导出为 CSV（带 UTF-8 BOM，Excel 可直接打开）
- 退出登录

## 环境准备

1. 安装 MySQL 8.x，确保服务运行在 `localhost:3306`
2. 数据库连接配置见 `src/main/java/util/DBUtil.java`，默认配置：

    | 项       | 值                                            |
    |----------|-----------------------------------------------|
    | URL      | jdbc:mysql://localhost:3306/accounting_system |
    | 用户名   | root                                          |
    | 密码      | 123456                                        |

    如你的 MySQL 配置不同，请修改 `DBUtil.java` 中对应字段后重新编译。

3. 初始化数据库（创建库、表、测试数据）：

    ```bash
    mysql -u root -p < init.sql
    ```

## 编译与运行

项目已附带驱动 `lib/mysql-connector-java-8.0.33.jar`。

```bash
# 编译
rm -rf out && mkdir -p out
javac -encoding UTF-8 -cp "lib/mysql-connector-java-8.0.33.jar" \
  -d out $(find src/main/java -name "*.java")

# 运行
java -cp "out:lib/mysql-connector-java-8.0.33.jar" ui.LoginFrame
```

## 测试账号

初始化脚本 `init.sql` 已内置以下账号：

| 用户名 | 密码      | 角色   | 状态   | 说明                       |
|--------|-----------|--------|--------|----------------------------|
| admin  | admin123  | ADMIN  | ACTIVE | 管理员，可审批/管理用户    |
| user1  | user123   | USER   | ACTIVE | 普通用户，已带测试收支数据 |

> 新注册用户默认角色 `USER`、状态 `PENDING`，需管理员审核为 `ACTIVE` 后才能登录。

`user1` 已附带示例数据：4 个收入类型、6 个支出类型、4 条收入记录、8 条支出记录（2026 年 5–7 月），可直接体验查询与统计功能。

## 目录结构

```
.
├── init.sql                              # 数据库初始化脚本
├── lib/
│   └── mysql-connector-java-8.0.33.jar
├── jz.iml
└── src/main/java/
    ├── ui/                               # 界面层
    │   ├── LoginFrame.java               # 登录（程序入口）
    │   ├── RegisterFrame.java            # 注册
    │   ├── AdminFrame.java               # 管理员界面
    │   ├── UserFrame.java                # 普通用户主界面
    │   ├── IncomePanel.java              # 收入管理
    │   ├── ExpensePanel.java             # 支出管理
    │   ├── IncomeTypePanel.java          # 收入类型管理
    │   ├── ExpenseTypePanel.java         # 支出类型管理
    │   ├── StatisticsPanel.java          # 统计与导出
    │   ├── IncomeDialog.java             # 收入添加/编辑对话框
    │   ├── ExpenseDialog.java            # 支出添加/编辑对话框
    │   ├── IncomeTypeDialog.java         # 收入类型对话框
    │   └── ExpenseTypeDialog.java        # 支出类型对话框
    ├── dao/                              # 数据访问层
    │   ├── UserDAO.java
    │   ├── IncomeDAO.java
    │   ├── ExpenseDAO.java
    │   ├── IncomeTypeDAO.java
    │   └── ExpenseTypeDAO.java
    ├── model/                            # 实体类
    │   ├── User.java
    │   ├── Income.java
    │   ├── Expense.java
    │   ├── IncomeType.java
    │   └── ExpenseType.java
    ├── service/
    │   └── StatisticsService.java        # 统计与导出服务
    └── util/
        ├── DBUtil.java                   # 数据库连接工具
        └── BigDecimalHelper.java         # 金额累加助手
```

## 日期格式约定

界面中所有日期输入与显示统一使用 `yyyy-MM-dd`，例如 `2026-07-05`。
