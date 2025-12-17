package com.shen;

import com.shen.service.BudgetService;
import com.shen.service.impl.BudgetServiceImpl;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;

public class BudgetTest {
    public static void main(String[] args) {
        try {
            BudgetService budgetService = new BudgetServiceImpl();
            
            // 设置2025年12月的预算为1000元
            YearMonth dec2025 = YearMonth.of(2025, 12);
            budgetService.setBudget(dec2025, "1000.00", null);
            
            System.out.println("预算设置成功!");
            
            // 获取并显示预算
            var budget = budgetService.getBudget(dec2025, null);
            if (budget != null) {
                System.out.println("预算详情: " + budget.getYearMonth() + ", 金额: $" + budget.getAmount());
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}