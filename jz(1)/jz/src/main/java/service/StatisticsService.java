package service;

import dao.*;
import model.*;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 统计和导出服务类
 */
public class StatisticsService {
    private IncomeDAO incomeDAO = new IncomeDAO();
    private ExpenseDAO expenseDAO = new ExpenseDAO();
    
    /**
     * 统计指定时间范围内的收入
     */
    public Map<String, BigDecimal> statisticsIncome(int userId, Date startDate, Date endDate, String groupBy) {
        List<Income> incomes = incomeDAO.search(userId, null, startDate, endDate, null, null);
        Map<String, BigDecimal> stats = new LinkedHashMap<>();
        SimpleDateFormat sdf = getDateFormat(groupBy);
        
        for (Income income : incomes) {
            String key = sdf.format(income.getIncomeDate());
            BigDecimal total = stats.getOrDefault(key, BigDecimal.ZERO);
            stats.put(key, total.add(income.getAmount()));
        }
        
        return stats;
    }
    
    /**
     * 统计指定时间范围内的支出
     */
    public Map<String, BigDecimal> statisticsExpense(int userId, Date startDate, Date endDate, String groupBy) {
        List<Expense> expenses = expenseDAO.search(userId, null, startDate, endDate, null, null);
        Map<String, BigDecimal> stats = new LinkedHashMap<>();
        SimpleDateFormat sdf = getDateFormat(groupBy);
        
        for (Expense expense : expenses) {
            String key = sdf.format(expense.getExpenseDate());
            BigDecimal total = stats.getOrDefault(key, BigDecimal.ZERO);
            stats.put(key, total.add(expense.getAmount()));
        }
        
        return stats;
    }
    
    /**
     * 按类型统计收入
     */
    public Map<String, BigDecimal> statisticsIncomeByType(int userId, Date startDate, Date endDate) {
        List<Income> incomes = incomeDAO.search(userId, null, startDate, endDate, null, null);
        Map<String, BigDecimal> stats = new LinkedHashMap<>();
        
        for (Income income : incomes) {
            String typeName = income.getTypeName();
            BigDecimal total = stats.getOrDefault(typeName, BigDecimal.ZERO);
            stats.put(typeName, total.add(income.getAmount()));
        }
        
        return stats;
    }
    
    /**
     * 按类型统计支出
     */
    public Map<String, BigDecimal> statisticsExpenseByType(int userId, Date startDate, Date endDate) {
        List<Expense> expenses = expenseDAO.search(userId, null, startDate, endDate, null, null);
        Map<String, BigDecimal> stats = new LinkedHashMap<>();
        
        for (Expense expense : expenses) {
            String typeName = expense.getTypeName();
            BigDecimal total = stats.getOrDefault(typeName, BigDecimal.ZERO);
            stats.put(typeName, total.add(expense.getAmount()));
        }
        
        return stats;
    }
    
    /**
     * 导出收入数据到CSV
     */
    public boolean exportIncome(int userId, String filePath) {
        List<Income> incomes = incomeDAO.getByUserId(userId);
        try (FileWriter writer = new FileWriter(filePath)) {
            // 写入UTF-8 BOM，使Excel正确识别中文
            writer.write("\uFEFF");
            // 写入表头
            writer.write("ID,类型,金额,日期,描述\n");
            // 写入数据
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            for (Income income : incomes) {
                writer.write(String.format("%d,%s,%s,%s,%s\n",
                        income.getId(),
                        income.getTypeName(),
                        income.getAmount(),
                        sdf.format(income.getIncomeDate()),
                        income.getDescription() == null ? "" : income.getDescription()));
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * 导出支出数据到CSV
     */
    public boolean exportExpense(int userId, String filePath) {
        List<Expense> expenses = expenseDAO.getByUserId(userId);
        try (FileWriter writer = new FileWriter(filePath)) {
            // 写入UTF-8 BOM，使Excel正确识别中文
            writer.write("\uFEFF");
            // 写入表头
            writer.write("ID,类型,金额,日期,描述\n");
            // 写入数据
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            for (Expense expense : expenses) {
                writer.write(String.format("%d,%s,%s,%s,%s\n",
                        expense.getId(),
                        expense.getTypeName(),
                        expense.getAmount(),
                        sdf.format(expense.getExpenseDate()),
                        expense.getDescription() == null ? "" : expense.getDescription()));
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private SimpleDateFormat getDateFormat(String groupBy) {
        if ("year".equals(groupBy)) {
            return new SimpleDateFormat("yyyy");
        } else if ("month".equals(groupBy)) {
            return new SimpleDateFormat("yyyy-MM");
        } else {
            return new SimpleDateFormat("yyyy-MM-dd");
        }
    }
}
