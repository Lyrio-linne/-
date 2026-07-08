package dao;

import model.ExpenseType;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 支出类型数据访问类
 */
public class ExpenseTypeDAO {
    
    /**
     * 添加支出类型
     */
    public boolean add(ExpenseType expenseType) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO expense_types (user_id, type_name, description) VALUES (?, ?, ?)";//连接数据库
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, expenseType.getUserId());
            pstmt.setString(2, expenseType.getTypeName());
            pstmt.setString(3, expenseType.getDescription());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
    
    /**
     * 更新支出类型
     */
    public boolean update(ExpenseType expenseType) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE expense_types SET type_name = ?, description = ? WHERE id = ? AND user_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, expenseType.getTypeName());
            pstmt.setString(2, expenseType.getDescription());
            pstmt.setInt(3, expenseType.getId());
            pstmt.setInt(4, expenseType.getUserId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
    
    /**
     * 删除支出类型
     */
    public boolean delete(int id, int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM expense_types WHERE id = ? AND user_id = ?";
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
     * 根据用户ID获取所有支出类型
     */
    public List<ExpenseType> getByUserId(int userId) {
        List<ExpenseType> types = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM expense_types WHERE user_id = ? ORDER BY create_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                ExpenseType type = new ExpenseType();
                type.setId(rs.getInt("id"));
                type.setUserId(rs.getInt("user_id"));
                type.setTypeName(rs.getString("type_name"));
                type.setDescription(rs.getString("description"));
                type.setCreateTime(rs.getTimestamp("create_time"));
                types.add(type);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return types;
    }
}
