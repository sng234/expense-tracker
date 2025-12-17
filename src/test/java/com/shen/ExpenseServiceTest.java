package com.shen;

import com.shen.entity.Expense;
import com.shen.enums.CategoryType;
import com.shen.service.ExpenseService;
import com.shen.service.impl.ExpenseServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ExpenseServiceTest {
    public static void main(String[] args) {
        try {
            // 创建费用服务
            ExpenseService expenseService = new ExpenseServiceImpl();
            
            // 测试添加费用
            Expense expense1 = expenseService.addExpense(
                "午餐", 
                "25.50", 
                LocalDate.now(), 
                CategoryType.FOOD
            );
            
            System.out.println("添加费用成功: " + expense1);
            
            // 测试查找费用
            Optional<Expense> foundExpense = expenseService.findExpenseById(expense1.getId());
            if (foundExpense.isPresent()) {
                System.out.println("找到费用: " + foundExpense.get());
            } else {
                System.out.println("未找到费用");
            }
            
            // 测试获取所有费用
            List<Expense> allExpenses = expenseService.getAllExpenses();
            System.out.println("所有费用数量: " + allExpenses.size());
            
            // 测试根据类别获取费用
            List<Expense> foodExpenses = expenseService.getExpensesByCategory(CategoryType.FOOD);
            System.out.println("餐饮费用数量: " + foodExpenses.size());
            
            // 测试计算总费用
            double total = expenseService.calculateTotalExpenses(allExpenses);
            System.out.println("总费用: $" + total);
            
            // 测试删除费用
            boolean deleted = expenseService.deleteExpense(expense1.getId());
            if (deleted) {
                System.out.println("费用删除成功");
            } else {
                System.out.println("费用删除失败");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}