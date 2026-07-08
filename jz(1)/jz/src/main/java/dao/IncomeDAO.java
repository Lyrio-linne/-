package dao;

import model.Income;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

/**
 * 收入记录数据访问类
 */
public class IncomeDAO {
    
    /**
     * 添加收入记录
     */
    public boolean add(Income income) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO incomes (user_id, type_id, amount, income_date, description) VALUES (?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, income.getUserId());
            pstmt.setInt(2, income.getTypeId());
            pstmt.setBigDecimal(3, income.getAmount());
            pstmt.setDate(4, new java.sql.Date(income.getIncomeDate().getTime()));
            pstmt.setString(5, income.getDescription());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
    
    /**
     * 更新收入记录
     */
    public boolean update(Income income) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE incomes SET type_id = ?, amount = ?, income_date = ?, description = ? WHERE id = ? AND user_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, income.getTypeId());
            pstmt.setBigDecimal(2, income.getAmount());
            pstmt.setDate(3, new java.sql.Date(income.getIncomeDate().getTime()));
            pstmt.setString(4, income.getDescription());
            pstmt.setInt(5, income.getId());
            pstmt.setInt(6, income.getUserId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
    
    /**
     * 删除收入记录
     */
    public boolean delete(int id, int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM incomes WHERE id = ? AND user_id = ?";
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
     * 根据用户ID获取所有收入记录
     */
    public List<Income> getByUserId(int userId) {
        List<Income> incomes = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT i.*, it.type_name FROM incomes i " +
                        "LEFT JOIN income_types it ON i.type_id = it.id " +
                        "WHERE i.user_id = ? ORDER BY i.income_date DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Income income = new Income();
                income.setId(rs.getInt("id"));
                income.setUserId(rs.getInt("user_id"));
                income.setTypeId(rs.getInt("type_id"));
                income.setTypeName(rs.getString("type_name"));
                income.setAmount(rs.getBigDecimal("amount"));
                income.setIncomeDate(rs.getDate("income_date"));
                income.setDescription(rs.getString("description"));
                income.setCreateTime(rs.getTimestamp("create_time"));
                incomes.add(income);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return incomes;
    }
    
    /**
     * 根据条件查询收入记录
     */
    public List<Income> search(int userId, Integer typeId, Date startDate, Date endDate, Double minAmount, Double maxAmount) {
        List<Income> incomes = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder("SELECT i.*, it.type_name FROM incomes i " +
                    "LEFT JOIN income_types it ON i.type_id = it.id WHERE i.user_id = ?");
            
            if (typeId != null) {
                sql.append(" AND i.type_id = ?");
            }
            if (startDate != null) {
                sql.append(" AND i.income_date >= ?");
            }
            if (endDate != null) {
                sql.append(" AND i.income_date <= ?");
            }
            if (minAmount != null) {
                sql.append(" AND i.amount >= ?");
            }
            if (maxAmount != null) {
                sql.append(" AND i.amount <= ?");
            }
            sql.append(" ORDER BY i.income_date DESC");
            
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
            while (rs.next()) {
                Income income = new Income();
                income.setId(rs.getInt("id"));
                income.setUserId(rs.getInt("user_id"));
                income.setTypeId(rs.getInt("type_id"));
                income.setTypeName(rs.getString("type_name"));
                income.setAmount(rs.getBigDecimal("amount"));
                income.setIncomeDate(rs.getDate("income_date"));
                income.setDescription(rs.getString("description"));
                income.setCreateTime(rs.getTimestamp("create_time"));
                incomes.add(income);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return incomes;
    }
}
