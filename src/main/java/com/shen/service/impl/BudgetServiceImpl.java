package com.shen.service.impl;

import com.shen.convert.BudgetConvert;
import com.shen.entity.Budget;
import com.shen.service.BudgetService;
import com.shen.utils.GenericJsonDataManager;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Optional;

/**
 * 预算服务实现类
 */
public class BudgetServiceImpl implements BudgetService {
    private final GenericJsonDataManager<Budget> budgetManager;
    
    public BudgetServiceImpl() throws IOException {
        this.budgetManager = new GenericJsonDataManager<>(new BudgetConvert(), "budgets.json");
    }
    
    public BudgetServiceImpl(GenericJsonDataManager<Budget> budgetManager) {
        this.budgetManager = budgetManager;
    }
    
    @Override
    public Budget setBudget(YearMonth yearMonth, String amount, String category) {
        // 检查是否已存在该月的预算
        Optional<Budget> existingBudget = budgetManager.findFirst(budget -> 
            budget.getYearMonth().equals(yearMonth) && 
            (category == null ? budget.getCategory() == null : category.equals(budget.getCategory()))
        );
        
        Budget budget;
        BigDecimal budgetAmount = new BigDecimal(amount.replace("$", ""));
        
        if (existingBudget.isPresent()) {
            // 更新现有预算
            budget = existingBudget.get();
            budget.setAmount(budgetAmount);
        } else {
            // 创建新预算
            budget = Budget.builder()
                    .id(budgetManager.getNextId())
                    .yearMonth(yearMonth)
                    .amount(budgetAmount)
                    .spentAmount(BigDecimal.ZERO)
                    .category(category)
                    .build();
        }
        
        budgetManager.add(budget);
        return budget;
    }
    
    @Override
    public Budget getBudget(YearMonth yearMonth, String category) {
        Optional<Budget> budget = budgetManager.findFirst(b -> 
            b.getYearMonth().equals(yearMonth) && 
            (category == null ? b.getCategory() == null : category.equals(b.getCategory()))
        );
        return budget.orElse(null);
    }
    
    @Override
    public boolean isOverBudget(YearMonth yearMonth, double actualSpending, String category) {
        Budget budget = getBudget(yearMonth, category);
        if (budget == null) {
            return false; // 没有设置预算，不算超支
        }
        BigDecimal spending = BigDecimal.valueOf(actualSpending);
        return spending.compareTo(budget.getAmount()) > 0;
    }
    
    @Override
    public String getBudgetReport(YearMonth yearMonth, double actualSpending, String category) {
        Budget budget = getBudget(yearMonth, category);
        if (budget == null) {
            return "未设置预算";
        }
        
        BigDecimal budgetAmount = budget.getAmount();
        BigDecimal spending = BigDecimal.valueOf(actualSpending);
        BigDecimal remaining = budgetAmount.subtract(spending);
        BigDecimal percentage = spending.multiply(BigDecimal.valueOf(100))
                .divide(budgetAmount, 2, BigDecimal.ROUND_HALF_UP);
        
        StringBuilder report = new StringBuilder();
        report.append("预算: $").append(budgetAmount).append("\n");
        report.append("实际支出: $").append(spending).append("\n");
        report.append("剩余: $").append(remaining).append("\n");
        report.append("使用率: ").append(percentage).append("%\n");
        
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            report.append("⚠️ 警告: 已超出预算 $").append(remaining.abs()).append("\n");
        } else if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) {
            report.append("⚠️ 提醒: 预算使用已超过80%\n");
        }
        
        return report.toString();
    }
}