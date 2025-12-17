package com.shen.service.impl;

import com.shen.convert.ExpenseConvert;
import com.shen.entity.Expense;
import com.shen.enums.CategoryType;
import com.shen.service.ExpenseService;
import com.shen.utils.GenericJsonDataManager;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 费用服务实现类
 */
public class ExpenseServiceImpl implements ExpenseService {
    private final GenericJsonDataManager<Expense> expenseManager;
    
    public ExpenseServiceImpl() throws IOException {
        this.expenseManager = new GenericJsonDataManager<>(new ExpenseConvert(), 
            "src/main/resources/expense.json");
    }
    
    public ExpenseServiceImpl(GenericJsonDataManager<Expense> expenseManager) {
        this.expenseManager = expenseManager;
    }
    
    @Override
    public Expense addExpense(String description, String amount, LocalDate date, CategoryType category) {
        // 检查金额是否为负数
        try {
            if (Double.valueOf(amount) < 0) {
                throw new IllegalArgumentException("金额不能为负");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("金额格式不正确");
        }
        
        Expense expense = Expense.builder()
                .id(expenseManager.getNextId())
                .date(date)
                .description(description)
                .amount(amount)
                .category(category)
                .build();
                
        return expenseManager.add(expense);
    }
    
    @Override
    public boolean deleteExpense(Integer id) {
        return expenseManager.delete(id);
    }
    
    @Override
    public List<Expense> getAllExpenses() {
        return expenseManager.findAll();
    }
    
    @Override
    public List<Expense> getExpensesByCategory(CategoryType category) {
        return expenseManager.findByCondition(expense -> 
            expense.getCategory() != null && expense.getCategory().equals(category));
    }
    
    @Override
    public List<Expense> getExpensesByMonth(int month) {
        return expenseManager.findByCondition(expense -> 
            expense.getDate() != null && expense.getDate().getMonthValue() == month);
    }
    
    @Override
    public Optional<Expense> findExpenseById(Integer id) {
        return expenseManager.findById(id);
    }
    
    @Override
    public Optional<Expense> findExistingExpense(String description, String amount, LocalDate date, CategoryType category) {
        return expenseManager.findFirst(expense ->
                expense.getDescription().equals(description) &&
                        expense.getAmount().equals(amount) &&
                        expense.getDate().equals(date) &&
                        expense.getCategory().equals(category));
    }
    
    @Override
    public double calculateTotalExpenses(List<Expense> expenses) {
        return expenses.stream()
                .mapToDouble(expense -> Double.parseDouble(expense.getAmount().replace("$", "")))
                .sum();
    }
}