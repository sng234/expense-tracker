package com.shen.service;

import com.shen.entity.Budget;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * 预算服务接口
 */
public interface BudgetService {
    /**
     * 设置预算
     * @param yearMonth 年月
     * @param amount 预算金额
     * @param category 类别（可选）
     * @return 创建的预算对象
     */
    Budget setBudget(YearMonth yearMonth, String amount, String category);
    
    /**
     * 获取指定年月的预算
     * @param yearMonth 年月
     * @param category 类别（可选）
     * @return 预算对象，如果不存在则返回null
     */
    Budget getBudget(YearMonth yearMonth, String category);
    
    /**
     * 检查是否超出预算
     * @param yearMonth 年月
     * @param actualSpending 实际支出
     * @param category 类别（可选）
     * @return 如果超出预算返回true，否则返回false
     */
    boolean isOverBudget(YearMonth yearMonth, double actualSpending, String category);
    
    /**
     * 获取预算使用情况报告
     * @param yearMonth 年月
     * @param actualSpending 实际支出
     * @param category 类别（可选）
     * @return 预算使用情况报告
     */
    String getBudgetReport(YearMonth yearMonth, double actualSpending, String category);
}