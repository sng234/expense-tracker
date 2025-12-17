package com.shen;

import com.shen.entity.Budget;
import com.shen.service.BudgetService;
import com.shen.service.impl.BudgetServiceImpl;

import java.time.YearMonth;

public class BudgetServiceTest {
    public static void main(String[] args) {
        try {
            // 创建预算服务
            BudgetService budgetService = new BudgetServiceImpl();
            
            // 测试设置预算
            YearMonth yearMonth = YearMonth.of(2025, 12);
            Budget budget = budgetService.setBudget(yearMonth, "1000.00", "餐饮");
            
            System.out.println("设置预算成功: " + budget);
            
            // 测试获取预算
            Budget retrievedBudget = budgetService.getBudget(yearMonth, "餐饮");
            if (retrievedBudget != null) {
                System.out.println("获取预算成功: " + retrievedBudget);
            } else {
                System.out.println("未找到预算");
            }
            
            // 测试检查是否超出预算
            boolean overBudget = budgetService.isOverBudget(yearMonth, 1200.00, "餐饮");
            System.out.println("是否超出预算: " + overBudget);
            
            // 测试获取预算报告
            String report = budgetService.getBudgetReport(yearMonth, 800.00, "餐饮");
            System.out.println("预算报告:\n" + report);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}