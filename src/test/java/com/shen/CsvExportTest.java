package com.shen;

import com.shen.convert.ExpenseConvert;
import com.shen.entity.Expense;
import com.shen.enums.CategoryType;
import com.shen.utils.GenericJsonDataManager;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

public class CsvExportTest {
    public static void main(String[] args) {
        try {
            // 创建测试数据
            Expense expense1 = Expense.builder()
                    .id(1)
                    .date(LocalDate.now())
                    .description("午餐")
                    .amount("25.50")
                    .category(CategoryType.FOOD)
                    .build();

            Expense expense2 = Expense.builder()
                    .id(2)
                    .date(LocalDate.now().minusDays(1))
                    .description("交通费")
                    .amount("15.00")
                    .category(CategoryType.TRANSPORT)
                    .build();

            // 创建数据管理器
            GenericJsonDataManager<Expense> expenseManager = new GenericJsonDataManager<>(
                    new ExpenseConvert(),
                    "expenses.json"
            );

            // 添加测试数据
            expenseManager.add(expense1);
            expenseManager.add(expense2);

            // 导出为CSV
            String csvFilePath = "exported_expenses.csv";
            expenseManager.exportToCsv(csvFilePath);

            System.out.println("数据已成功导出到: " + new File(csvFilePath).getAbsolutePath());

            // 验证文件是否存在
            File csvFile = new File(csvFilePath);
            if (csvFile.exists()) {
                System.out.println("CSV文件创建成功!");
                System.out.println("文件大小: " + csvFile.length() + " 字节");
                
                // 读取并显示CSV内容
                try (java.util.Scanner scanner = new java.util.Scanner(csvFile)) {
                    System.out.println("CSV文件内容:");
                    while (scanner.hasNextLine()) {
                        System.out.println(scanner.nextLine());
                    }
                }
            } else {
                System.out.println("CSV文件创建失败!");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}