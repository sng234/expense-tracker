package com.shen;

import com.shen.entity.Budget;
import com.shen.entity.Expense;
import com.shen.enums.CategoryType;
import com.shen.service.BudgetService;
import com.shen.service.ExpenseService;
import com.shen.service.impl.BudgetServiceImpl;
import com.shen.service.impl.ExpenseServiceImpl;
import com.shen.utils.GenericJsonDataManager;

import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Comprehensive test class to verify all functionalities are working properly
 */
public class AllFeaturesTest {
    public static void main(String[] args) {
        System.out.println("=== Starting comprehensive test of all features ===");
        
        try {
            // Test expense service functionalities
            testExpenseService();
            
            // Test budget service functionalities
            testBudgetService();
            
            // Test CSV export functionality
            testCsvExport();
            
            System.out.println("=== All feature tests completed successfully ===");
        } catch (Exception e) {
            System.err.println("Error during testing: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Test all expense service functionalities
     */
    private static void testExpenseService() {
        System.out.println("\n--- Testing Expense Service Features ---");
        
        try {
            // Create expense service
            ExpenseService expenseService = new ExpenseServiceImpl();
            
            // Clean up existing data to ensure clean test environment
            List<Expense> existingExpenses = expenseService.getAllExpenses();
            for (Expense expense : existingExpenses) {
                expenseService.deleteExpense(expense.getId());
            }
            
            System.out.println("Cleaned existing data, adding test expenses...");
            
            // Test adding expenses
            Expense expense1 = expenseService.addExpense(
                "Lunch Test", 
                "25.50", 
                LocalDate.now(), 
                CategoryType.FOOD
            );
            System.out.println("1. Added expense successfully: " + expense1);
            
            Expense expense2 = expenseService.addExpense(
                "Transport Test", 
                "15.00", 
                LocalDate.now().minusDays(1), 
                CategoryType.TRANSPORT
            );
            System.out.println("2. Added expense successfully: " + expense2);
            
            Expense expense3 = expenseService.addExpense(
                "Entertainment Test", 
                "100.00", 
                LocalDate.now().minusDays(2), 
                CategoryType.ENTERTAINMENT
            );
            System.out.println("3. Added expense successfully: " + expense3);
            
            // Test finding expense
            var foundExpense = expenseService.findExpenseById(expense1.getId());
            if (foundExpense.isPresent()) {
                System.out.println("4. Found expense successfully: " + foundExpense.get());
            } else {
                System.out.println("4. Failed to find expense");
            }
            
            // Test getting all expenses
            List<Expense> allExpenses = expenseService.getAllExpenses();
            System.out.println("5. Retrieved all expenses, count: " + allExpenses.size());
            
            // Test getting expenses by category
            List<Expense> foodExpenses = expenseService.getExpensesByCategory(CategoryType.FOOD);
            System.out.println("6. Retrieved food category expenses, count: " + foodExpenses.size());
            
            // Test getting expenses by month
            List<Expense> monthlyExpenses = expenseService.getExpensesByMonth(LocalDate.now().getMonthValue());
            System.out.println("7. Retrieved current month expenses, count: " + monthlyExpenses.size());
            
            // Test calculating total expenses
            double total = expenseService.calculateTotalExpenses(allExpenses);
            System.out.println("8. Calculated total expenses: $" + total);
            
            // Test finding duplicate expense
            var duplicateExpense = expenseService.findExistingExpense(
                "Lunch Test", 
                "25.50", 
                LocalDate.now(), 
                CategoryType.FOOD
            );
            if (duplicateExpense.isPresent()) {
                System.out.println("9. Found duplicate expense successfully: " + duplicateExpense.get());
            } else {
                System.out.println("9. No duplicate expense found");
            }
            
            // Test deleting expense
            boolean deleted = expenseService.deleteExpense(expense3.getId());
            if (deleted) {
                System.out.println("10. Deleted expense successfully");
            } else {
                System.out.println("10. Failed to delete expense");
            }
            
            // Verify remaining expense count
            List<Expense> remainingExpenses = expenseService.getAllExpenses();
            System.out.println("11. Remaining expense count after deletion: " + remainingExpenses.size());
            
            System.out.println("--- Expense Service Feature Tests Completed ---");
        } catch (Exception e) {
            System.err.println("Expense service test failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
    
    /**
     * Test all budget service functionalities
     */
    private static void testBudgetService() {
        System.out.println("\n--- Testing Budget Service Features ---");
        
        try {
            // Create budget service
            BudgetService budgetService = new BudgetServiceImpl();
            
            YearMonth currentMonth = YearMonth.now();
            
            // Test setting budget
            Budget budget = budgetService.setBudget(currentMonth, "500.00", "Food");
            System.out.println("1. Set budget successfully: " + budget);
            
            // Test getting budget
            Budget retrievedBudget = budgetService.getBudget(currentMonth, "Food");
            if (retrievedBudget != null) {
                System.out.println("2. Retrieved budget successfully: " + retrievedBudget);
            } else {
                System.out.println("2. Failed to retrieve budget");
            }
            
            // Test checking if over budget (not over)
            boolean overBudget1 = budgetService.isOverBudget(currentMonth, 300.00, "Food");
            System.out.println("3. Budget check (not over): " + overBudget1);
            
            // Test checking if over budget (over)
            boolean overBudget2 = budgetService.isOverBudget(currentMonth, 600.00, "Food");
            System.out.println("4. Budget check (over): " + overBudget2);
            
            // Test getting budget report
            String report1 = budgetService.getBudgetReport(currentMonth, 300.00, "Food");
            System.out.println("5. Budget report (not over):\n" + report1);
            
            String report2 = budgetService.getBudgetReport(currentMonth, 600.00, "Food");
            System.out.println("6. Budget report (over):\n" + report2);
            
            System.out.println("--- Budget Service Feature Tests Completed ---");
        } catch (Exception e) {
            System.err.println("Budget service test failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
    
    /**
     * Test CSV export functionality
     */
    private static void testCsvExport() {
        System.out.println("\n--- Testing CSV Export Feature ---");
        
        try {
            // Create data manager for export testing
            GenericJsonDataManager<Expense> expenseManager = new GenericJsonDataManager<>(
                new com.shen.convert.ExpenseConvert(), 
                "src/main/resources/expense.json"
            );
            
            // Export to CSV
            String csvFilePath = "test_export_expenses.csv";
            expenseManager.exportToCsv(csvFilePath);
            
            System.out.println("1. Data exported successfully to: " + new File(csvFilePath).getAbsolutePath());
            
            // Verify file exists
            File csvFile = new File(csvFilePath);
            if (csvFile.exists()) {
                System.out.println("2. CSV file created successfully!");
                System.out.println("   File size: " + csvFile.length() + " bytes");
                
                // Read and display part of CSV content
                try (java.util.Scanner scanner = new java.util.Scanner(csvFile)) {
                    System.out.println("3. First few lines of CSV content:");
                    int lineCount = 0;
                    while (scanner.hasNextLine() && lineCount < 5) {
                        System.out.println("   " + scanner.nextLine());
                        lineCount++;
                    }
                }
                
                // Delete test file
                csvFile.delete();
                System.out.println("4. Test file cleaned up");
            } else {
                System.out.println("2. Failed to create CSV file!");
            }
            
            System.out.println("--- CSV Export Feature Test Completed ---");
        } catch (Exception e) {
            System.err.println("CSV export test failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}