package com.shen;

import com.shen.command.CommandHandler;
import com.shen.service.ExpenseService;
import com.shen.service.BudgetService;
import com.shen.service.impl.ExpenseServiceImpl;
import com.shen.service.impl.BudgetServiceImpl;

import java.io.IOException;

public class Main {
    private static CommandHandler commandHandler;
    
    static {
        try {
            ExpenseService expenseService = new ExpenseServiceImpl();
            BudgetService budgetService = new BudgetServiceImpl();
            commandHandler = new CommandHandler(expenseService, budgetService);
        } catch (IOException e) {
            System.err.println("初始化服务失败: " + e.getMessage());
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        if (args.length < 3 || !args[0].equals("$") || !args[1].equals("expense-tracker")) {
            System.out.println("用法: $ expense-tracker <命令> [参数]");
            return;
        }
        
        switch (args[2]) {
            case "add":
                commandHandler.handleAddExpense(args);
                break;
            case "list":
                commandHandler.handleListExpenses(args);
                break;
            case "summary":
                commandHandler.handleSummary(args);
                break;
            case "delete":
                commandHandler.handleDeleteExpense(args);
                break;
            case "budget":
                commandHandler.handleBudget(args);
                break;
            case "export":
                commandHandler.handleExport(args);
                break;
            default:
                System.out.println("未知命令: " + args[2]);
                System.out.println("可用命令: add, list, summary, delete, budget, export");
        }
    }
}