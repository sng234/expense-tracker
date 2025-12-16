package com.shen;


import com.shen.convert.ExpenseConvert;
import com.shen.entity.Expense;
import com.shen.utils.GenericJsonDataManager;

import java.io.IOException;
import java.lang.management.OperatingSystemMXBean;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private final static ExpenseConvert convert = new ExpenseConvert();

    private final static GenericJsonDataManager<Expense> manager;

    static {
        try {
            manager = new GenericJsonDataManager<>(convert, "D:\\Software\\IntelliJ-IDEA-2025.1.1\\project\\expense-track-demo\\src\\main\\resources\\expense.json");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private static void addExpense(String str, String amount) {
        // 检查金额是否为负数
        try {
            if (Double.valueOf(amount) < 0) {
                System.out.println("金额不能为负");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("金额格式不正确");
            return;
        }

        // 查找是否存在相同的记录（相同描述、金额和日期）
        Optional<Expense> existExpense = manager.findFirst(expense ->
                expense.getDescription().equals(str) &&
                        expense.getAmount().equals(amount) &&
                        expense.getDate().equals(LocalDate.now()));

        if (existExpense.isPresent()) {
            System.out.println("已存在记录：" + existExpense.get().toString());
            System.out.println("请选择操作：1 或 2");
            System.out.println("1. 添加新纪录(可能是一笔新的消费)");
            System.out.println("2. 不添加新记录");
            Scanner in = new Scanner(System.in);
            String choice = in.next();
            if (choice.equals("1")) {
                Expense expense = Expense.builder()
                        .id(manager.getNextId())
                        .date(LocalDate.now())
                        .description(str)
                        .amount(amount)
                        .build();
                manager.add(expense);
                System.out.println("Expense added successfully (ID:" + expense.getId() + ")");
            } else if (choice.equals("2")) {
                System.out.println("OK");
            }
        } else {
            Expense expense = Expense.builder()
                    .id(manager.getNextId())
                    .date(LocalDate.now())
                    .description(str)
                    .amount(amount)
                    .build();
            manager.add(expense);
            System.out.println("Expense added successfully (ID:" + expense.getId() + ")");
        }
    }

    private static void list() {
        List<Expense> expenses = manager.findAll();

        if (expenses.isEmpty()) {
            System.out.println("暂无支出记录");
            return;
        }


        System.out.printf("%-6s %-14s %-25s %12s%n", "ID", "Date", "Description", "Amount");
        // 打印分隔线
        System.out.printf("%-6s %-14s %-25s %12s%n", "------", "--------------", "-------------------------", "------------");

        for (Expense expense : expenses) {
            System.out.printf("%-6d %-14s %-25s %12s%n",  //
                    expense.getId(),
                    expense.getDate(),
                    expense.getDescription().length() > 25 ?
                            expense.getDescription().substring(0, 22) + "..." :
                            expense.getDescription(),
                    expense.getAmount());  // 直接输出金额字符串
        }
    }



    private static  void delete(Integer id){
        boolean deleted = manager.delete(id);
        if(deleted){
            System.out.println("Expense deleted successfully");
        }else {
            System.out.println("Delete fail");
        }
    }





    public static void main(String[] args) {
        //列出所有支出
        delete(2);

    }
}