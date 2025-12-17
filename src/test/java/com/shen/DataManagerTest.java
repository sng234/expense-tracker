package com.shen;

import com.shen.convert.BudgetConvert;
import com.shen.entity.Budget;
import com.shen.utils.GenericJsonDataManager;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;

public class DataManagerTest {
    public static void main(String[] args) {
        try {
            // 测试GenericJsonDataManager是否能正确处理空文件
            GenericJsonDataManager<Budget> budgetManager = new GenericJsonDataManager<>(new BudgetConvert(), "budgets.json");
            
            System.out.println("DataManager初始化成功!");
            
            // 尝试添加一个预算
            Budget budget = Budget.builder()
                    .id(budgetManager.getNextId())
                    .yearMonth(YearMonth.of(2025, 12))
                    .amount(new BigDecimal("1000.00"))
                    .spentAmount(BigDecimal.ZERO)
                    .build();
                    
            Budget addedBudget = budgetManager.add(budget);
            System.out.println("预算添加成功! ID: " + addedBudget.getId());
            
        } catch (Exception e) {
            System.err.println("测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}