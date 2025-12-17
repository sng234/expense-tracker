package com.shen.service;

import com.shen.entity.Expense;
import com.shen.enums.CategoryType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 费用服务接口
 */
public interface ExpenseService {
    /**
     * 添加费用
     * @param description 描述
     * @param amount 金额
     * @param date 日期
     * @param category 类别
     * @return 添加的费用实体
     */
    Expense addExpense(String description, String amount, LocalDate date, CategoryType category);
    
    /**
     * 删除费用
     * @param id 费用ID
     * @return 是否删除成功
     */
    boolean deleteExpense(Integer id);
    
    /**
     * 获取所有费用
     * @return 费用列表
     */
    List<Expense> getAllExpenses();
    
    /**
     * 根据类别获取费用
     * @param category 类别
     * @return 费用列表
     */
    List<Expense> getExpensesByCategory(CategoryType category);
    
    /**
     * 根据月份获取费用
     * @param month 月份
     * @return 费用列表
     */
    List<Expense> getExpensesByMonth(int month);
    
    /**
     * 根据ID查找费用
     * @param id 费用ID
     * @return 费用实体Optional
     */
    Optional<Expense> findExpenseById(Integer id);
    
    /**
     * 查找符合条件的第一个费用
     * @param description 描述
     * @param amount 金额
     * @param date 日期
     * @param category 类别
     * @return 费用实体Optional
     */
    Optional<Expense> findExistingExpense(String description, String amount, LocalDate date, CategoryType category);
    
    /**
     * 计算总费用
     * @param expenses 费用列表
     * @return 总金额
     */
    double calculateTotalExpenses(List<Expense> expenses);
}