# Expense Track Demo

一个基于Java的个人费用跟踪系统，支持费用记录、预算管理和数据导出功能。

## 功能特性

### 1. 费用管理
- 添加费用记录（支持日期、描述、金额和类别）
- 删除费用记录
- 列出所有费用记录
- 按类别筛选费用记录
- 按月份查询费用记录
- 计算总费用

### 2. 预算管理
- 设置月度预算（支持按类别设置）
- 预算超支提醒
- 预算使用情况报告

### 3. 数据导出
- 将费用数据导出为CSV格式
- 支持数据备份和恢复

### 4. 类别管理
支持多种费用类别：
- 餐饮
- 交通
- 购物
- 娱乐
- 住房
- 医疗
- 教育
- 其他

## 技术架构

### 核心技术栈
- Java 17
- Maven 构建工具
- Lombok 简化Java代码
- Jakarta JSON API 处理JSON数据
- Jackson 处理CSV导出

### 数据存储
- 使用JSON文件作为本地数据存储
- 支持数据持久化和备份

### 项目结构
```
src/
├── main/
│   ├── java/com/shen/
│   │   ├── command/         # 命令处理
│   │   ├── convert/         # 数据转换器
│   │   ├── entity/          # 实体类
│   │   ├── enums/           # 枚举类
│   │   ├── implement/       # 接口定义
│   │   ├── service/         # 业务服务
│   │   ├── utils/           # 工具类
│   │   └── Main.java        # 主程序入口
│   └── resources/           # 资源文件
└── test/                    # 测试代码
    └── java/com/shen/
```

## 使用指南

### 编译项目
```bash
mvn compile
```

### 运行程序
```bash
# 添加费用
java -cp "target/classes;lib/*" com.shen.Main $ expense-tracker add --desc "午餐" --amount 25.50 --category 餐饮

# 列出所有费用
java -cp "target/classes;lib/*" com.shen.Main $ expense-tracker list

# 按类别列出费用
java -cp "target/classes;lib/*" com.shen.Main $ expense-tracker list 餐饮

# 删除费用
java -cp "target/classes;lib/*" com.shen.Main $ expense-tracker delete 1

# 设置预算
java -cp "target/classes;lib/*" com.shen.Main $ expense-tracker budget 2025 12 500.00 餐饮

# 查看月度汇总
java -cp "target/classes;lib/*" com.shen.Main $ expense-tracker summary 12

# 导出数据到CSV
java -cp "target/classes;lib/*" com.shen.Main $ expense-tracker export
```

### 运行测试
```bash
# 编译测试代码
mvn test-compile

# 运行综合测试
mvn exec:java -Dexec.mainClass="com.shen.TestRunner" -Dexec.classpathScope="test"
```

## 核心类说明

### Expense (费用实体)
表示一条费用记录，包含ID、日期、描述、金额和类别等信息。

### Budget (预算实体)
表示一个月度预算，包含ID、年月、预算金额、已支出金额和类别等信息。

### ExpenseService & BudgetService
业务服务接口及其实现，提供费用和预算管理的核心功能。

### GenericJsonDataManager
通用的JSON数据管理器，负责数据的持久化存储和检索。

### CommandHandler
命令处理器，解析用户输入并调用相应的服务方法。

## 测试

项目包含完整的单元测试和集成测试，确保各功能模块正常工作：

- `AllFeaturesTest.java` - 综合测试所有功能
- `ExpenseServiceTest.java` - 费用服务测试
- `BudgetServiceTest.java` - 预算服务测试
- `CsvExportTest.java` - CSV导出功能测试

运行所有测试：
```bash
mvn compile test-compile exec:java -Dexec.mainClass="com.shen.TestRunner" -Dexec.classpathScope="test"
```

## 依赖管理

项目使用Maven进行依赖管理，主要依赖包括：
- Lombok: 简化Java代码编写
- Jakarta JSON API: 处理JSON数据
- Jackson Databind & CSV: 处理数据序列化和CSV导出

## 注意事项

1. 首次运行时会自动创建数据文件
2. 数据存储在`src/main/resources/expense.json`文件中
3. CSV导出文件默认保存在项目根目录
4. 预算设置支持按类别进行精细化管理


## 项目网址
https://github.com/sng234/expense-tracker
