package com.shen.command;

import com.shen.entity.Expense;
import com.shen.enums.CategoryType;
import com.shen.service.ExpenseService;
import com.shen.service.BudgetService;
import com.shen.utils.GenericJsonDataManager;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Scanner;

/**
 * 命令处理器类
 */
public class CommandHandler {
    private final ExpenseService expenseService;
    private final BudgetService budgetService;
    
    public CommandHandler(ExpenseService expenseService, BudgetService budgetService) {
        this.expenseService = expenseService;
        this.budgetService = budgetService;
    }
    
    /**
     * 处理添加费用命令
     */
    public void handleAddExpense(String[] args) {
        if (args.length < 7) {
            System.out.println("参数不足");
            return;
        }
        
        String description = args[4];
        String amount = args[6];
        String type = args.length > 11 ? args[11] : "其他";
        
        // 解析日期
        LocalDate date;
        if (args.length >= 10) {
            try {
                int year = Integer.parseInt(args[7]);
                int month = Integer.parseInt(args[8]);
                int day = Integer.parseInt(args[9]);
                date = LocalDate.of(year, month, day);
            } catch (NumberFormatException | java.time.DateTimeException e) {
                System.out.println("日期格式错误");
                return;
            }
        } else {
            date = LocalDate.now();
        }
        
        // 解析类别
        CategoryType category = CategoryType.fromChineseNameSafe(type, CategoryType.OTHERS);
        
        // 检查是否已存在相同记录
        if (checkDuplicateExpense(description, amount, date, category)) {
            return;
        }
        
        try {
            Expense expense = expenseService.addExpense(description, amount, date, category);
            System.out.println("Expense added successfully (ID:" + expense.getId() + ")");
            
            // 检查预算
            checkBudgetAfterExpenseAdded(expense);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
    
    /**
     * 检查重复费用记录
     */
    private boolean checkDuplicateExpense(String description, String amount, LocalDate date, CategoryType category) {
        var existingExpense = expenseService.findExistingExpense(description, amount, date, category);
        if (existingExpense.isPresent()) {
            System.out.println("已存在记录：" + existingExpense.get().toString());
            System.out.println("请选择操作：1 或 2");
            System.out.println("1. 添加新纪录(可能是一笔新的消费)");
            System.out.println("2. 不添加新记录");
            
            Scanner in = new Scanner(System.in);
            String choice = in.next();
            
            if (!choice.equals("1")) {
                System.out.println("OK");
                return true;
            }
        }
        return false;
    }
    
    /**
     * 在添加支出后检查预算
     */
    private void checkBudgetAfterExpenseAdded(Expense expense) {
        YearMonth expenseMonth = YearMonth.from(expense.getDate());
        String category = expense.getCategory() != null ? expense.getCategory().getChineseName() : null;
        
        // 获取该月所有支出
        List<Expense> monthlyExpenses = expenseService.getAllExpenses().stream()
                .filter(e -> YearMonth.from(e.getDate()).equals(expenseMonth))
                .toList();
        
        // 计算实际支出
        double actualSpending = monthlyExpenses.stream()
                .mapToDouble(e -> Double.parseDouble(e.getAmount().replace("$", "")))
                .sum();
        
        // 检查是否超出预算
        if (budgetService.isOverBudget(expenseMonth, actualSpending, category)) {
            System.out.println("⚠️ 警告: 您已超出 " + expenseMonth + " 的预算!");
            System.out.println(budgetService.getBudgetReport(expenseMonth, actualSpending, category));
        } else {
            // 显示预算使用情况
            String report = budgetService.getBudgetReport(expenseMonth, actualSpending, category);
            if (!report.equals("未设置预算")) {
                System.out.println("预算使用情况:");
                System.out.println(report);
            }
        }
    }
    
    /**
     * 处理列出费用命令
     */
    public void handleListExpenses(String[] args) {
        List<Expense> expenses;
        
        if (args.length > 3 && args[3] != null) {
            // 根据类别筛选
            CategoryType category = CategoryType.fromChineseNameSafe(args[3], CategoryType.OTHERS);
            expenses = expenseService.getExpensesByCategory(category);
        } else {
            // 获取所有费用
            expenses = expenseService.getAllExpenses();
        }
        
        if (expenses.isEmpty()) {
            System.out.println("暂无支出记录");
            return;
        }
        
        System.out.printf("%-6s %-14s %-25s %12s %-6s%n", "ID", "Date", "Description", "Amount", "Type");
        // 打印分隔线
        System.out.printf("%-6s %-14s %-25s %12s %-6s%n", "------", "--------------", "-------------------------", "------------", "------");
        
        for (Expense expense : expenses) {
            System.out.printf("%-6d %-14s %-25s %12s %-6s%n",
                    expense.getId(),
                    expense.getDate(),
                    expense.getDescription().length() > 25 ?
                            expense.getDescription().substring(0, 22) + "..." :
                            expense.getDescription(),
                    expense.getAmount(),
                    expense.getCategory() != null ? expense.getCategory().getChineseName() : "未知");
        }
    }
    
    /**
     * 处理删除费用命令
     */
    public void handleDeleteExpense(String[] args) {
        if (args.length < 5) {
            System.out.println("参数不足");
            return;
        }
        
        try {
            int id = Integer.parseInt(args[4]);
            boolean deleted = expenseService.deleteExpense(id);
            if (deleted) {
                System.out.println("Expense deleted successfully");
            } else {
                System.out.println("Delete fail");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID格式错误");
        }
    }
    
    /**
     * 处理汇总命令
     */
    public void handleSummary(String[] args) {
        List<Expense> expenses;
        
        if (args.length > 4 && args[4] != null) {
            try {
                int month = Integer.parseInt(args[4]);
                if (month >= 1 && month <= 12) {
                    expenses = expenseService.getExpensesByMonth(month);
                } else {
                    System.out.println("你输入的月份不合法");
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("月份格式错误");
                return;
            }
        } else {
            expenses = expenseService.getAllExpenses();
        }
        
        if (expenses.isEmpty()) {
            System.out.println("暂无支出记录");
            return;
        }
        
        double sum = expenseService.calculateTotalExpenses(expenses);
        System.out.println("Total expenses $" + sum);
    }
    
    /**
     * 处理预算命令
     */
    public void handleBudget(String[] args) {
        if (args.length < 6) {
            System.out.println("用法: $ expense-tracker budget <年份> <月份> <预算金额> [类别]");
            return;
        }
        
        try {
            int year = Integer.parseInt(args[3]);
            int month = Integer.parseInt(args[4]);
            String budgetAmount = args[5];
            String category = args.length > 6 ? args[6] : null;
            
            YearMonth yearMonth = YearMonth.of(year, month);
            budgetService.setBudget(yearMonth, budgetAmount, category);
            
            System.out.println("预算设置成功: " + yearMonth + " 金额: $" + budgetAmount);
        } catch (NumberFormatException e) {
            System.out.println("参数格式错误");
        }
    }
    
    /**
     * 处理导出命令
     */
    public void handleExport(String[] args) {
        try {
            GenericJsonDataManager<Expense> expenseManager = new GenericJsonDataManager<>(
                    new com.shen.convert.ExpenseConvert(), 
                    "src/main/resources/expense.json");
            expenseManager.exportToCsv("expense.csv");
            System.out.println("数据已成功导出到: expense.csv");
        } catch (Exception e) {
            System.out.println("导出失败: " + e.getMessage());
        }
    }
}