package dao;

import model.Expense;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

/**
 * 支出记录数据访问类
 */
public class ExpenseDAO {
    
    /**
     * 添加支出记录
     */
    public boolean add(Expense expense) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO expenses (user_id, type_id, amount, expense_date, description) VALUES (?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);//防注入
            pstmt.setInt(1, expense.getUserId());//预编译
            pstmt.setInt(2, expense.getTypeId());
            pstmt.setBigDecimal(3, expense.getAmount());
            pstmt.setDate(4, new java.sql.Date(expense.getExpenseDate().getTime()));
            pstmt.setString(5, expense.getDescription());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
    
    /**
     * 更新支出记录
     */
    public boolean update(Expense expense) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE expenses SET type_id = ?, amount = ?, expense_date = ?, description = ? WHERE id = ? AND user_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, expense.getTypeId());
            pstmt.setBigDecimal(2, expense.getAmount());
            pstmt.setDate(3, new java.sql.Date(expense.getExpenseDate().getTime()));
            pstmt.setString(4, expense.getDescription());
            pstmt.setInt(5, expense.getId());
            pstmt.setInt(6, expense.getUserId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
    
    /**
     * 删除支出记录
     */
    public boolean delete(int id, int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM expenses WHERE id = ? AND user_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
    
    /**
     * 根据用户ID获取所有支出记录
     */
    public List<Expense> getByUserId(int userId) {
        List<Expense> expenses = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT e.*, et.type_name FROM expenses e " +
                        "LEFT JOIN expense_types et ON e.type_id = et.id " +
                        "WHERE e.user_id = ? ORDER BY e.expense_date DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Expense expense = new Expense();
                expense.setId(rs.getInt("id"));
                expense.setUserId(rs.getInt("user_id"));
                expense.setTypeId(rs.getInt("type_id"));
                expense.setTypeName(rs.getString("type_name"));
                expense.setAmount(rs.getBigDecimal("amount"));
                expense.setExpenseDate(rs.getDate("expense_date"));
                expense.setDescription(rs.getString("description"));
                expense.setCreateTime(rs.getTimestamp("create_time"));
                expenses.add(expense);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return expenses;
    }
    
    /**
     * 根据条件查询支出记录
     */
    public List<Expense> search(int userId, Integer typeId, Date startDate, Date endDate, Double minAmount, Double maxAmount) {
        List<Expense> expenses = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder("SELECT e.*, et.type_name FROM expenses e " +
                    "LEFT JOIN expense_types et ON e.type_id = et.id WHERE e.user_id = ?");
            //占位符计数器，从 1 开始先赋值用户 ID
            if (typeId != null) {
                sql.append(" AND e.type_id = ?");
            }
            if (startDate != null) {
                sql.append(" AND e.expense_date >= ?");
            }
            if (endDate != null) {
                sql.append(" AND e.expense_date <= ?");
            }
            if (minAmount != null) {
                sql.append(" AND e.amount >= ?");
            }
            if (maxAmount != null) {
                sql.append(" AND e.amount <= ?");
            }
            sql.append(" ORDER BY e.expense_date DESC");
            
            pstmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, userId);
            if (typeId != null) {
                pstmt.setInt(paramIndex++, typeId);
            }
            if (startDate != null) {
                pstmt.setDate(paramIndex++, new java.sql.Date(startDate.getTime()));
            }
            if (endDate != null) {
                pstmt.setDate(paramIndex++, new java.sql.Date(endDate.getTime()));
            }
            if (minAmount != null) {
                pstmt.setDouble(paramIndex++, minAmount);
            }
            if (maxAmount != null) {
                pstmt.setDouble(paramIndex++, maxAmount);
            }
            
            rs = pstmt.executeQuery();
            while (rs.next()) {                 //循环遍历每一行查询结果
                Expense expense = new Expense();
                expense.setId(rs.getInt("id"));
                expense.setUserId(rs.getInt("user_id"));
                expense.setTypeId(rs.getInt("type_id"));
                expense.setTypeName(rs.getString("type_name"));
                expense.setAmount(rs.getBigDecimal("amount"));
                expense.setExpenseDate(rs.getDate("expense_date"));
                expense.setDescription(rs.getString("description"));
                expense.setCreateTime(rs.getTimestamp("create_time"));
                expenses.add(expense);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return expenses;
    }
}
