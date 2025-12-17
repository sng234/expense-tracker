package com.shen;

import com.shen.convert.ExpenseConvert;
import com.shen.entity.Expense;
import com.shen.utils.GenericJsonDataManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

public class ExpenseAddTest {

    private static GenericJsonDataManager<Expense> manager;
    private static ExpenseConvert convert = new ExpenseConvert();

    public static void main(String[] args) {
        try {
            // 创建测试数据目录
            Path testDataDir = Paths.get("src", "test", "resources");
            if (!Files.exists(testDataDir)) {
                Files.createDirectories(testDataDir);
            }

            // 初始化数据管理器
            String testFilePath = "src/test/resources/test_expense.json";
            manager = new GenericJsonDataManager<>(convert, testFilePath);

            // 测试添加支出功能
            testAddExpense();
            
            // 清理测试文件
            cleanupTestFile(testFilePath);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void testAddExpense() {
        System.out.println("开始测试添加支出功能...");
        
        // 测试1: 添加正常的支出记录
        Expense expense1 = Expense.builder()
                .id(manager.getNextId())
                .date(LocalDate.now())
                .description("午餐")
                .amount("25.50")
                .build();
        
        Expense addedExpense1 = manager.add(expense1);
        System.out.println("测试1 - 添加正常支出记录: " + (addedExpense1 != null ? "成功" : "失败"));
        if (addedExpense1 != null) {
            System.out.println("  添加的记录: " + addedExpense1.toString());
        }
        
        // 测试2: 添加带有美元符号的金额
        Expense expense2 = Expense.builder()
                .id(manager.getNextId())
                .date(LocalDate.now())
                .description("晚餐")
                .amount("$30.00")
                .build();
        
        Expense addedExpense2 = manager.add(expense2);
        System.out.println("测试2 - 添加带美元符号的金额: " + (addedExpense2 != null ? "成功" : "失败"));
        if (addedExpense2 != null) {
            System.out.println("  添加的记录: " + addedExpense2.toString());
        }
        
        // 测试3: 验证重复记录检测功能
        System.out.println("测试3 - 验证重复记录检测功能:");
        // 这个测试需要在Main.java中完善逻辑
        
        // 输出所有记录
        System.out.println("\n当前所有支出记录:");
        manager.findAll().forEach(expense -> System.out.println("  " + expense.toString()));
        
        System.out.println("测试完成。");
    }

    private static void cleanupTestFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
            System.out.println("测试文件已清理。");
        } catch (IOException e) {
            System.out.println("清理测试文件时出错: " + e.getMessage());
        }
    }
}