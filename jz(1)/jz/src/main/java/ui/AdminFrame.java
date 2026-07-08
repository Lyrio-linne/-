package ui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * 管理员界面
 */
public class AdminFrame extends JFrame {
    private User currentUser;
    private UserDAO userDAO = new UserDAO();
    private JTable pendingTable;
    private JTable userTable;
    private DefaultTableModel pendingTableModel;
    private DefaultTableModel userTableModel;
    
    public AdminFrame(User user) {
        this.currentUser = user;
        setTitle("管理员界面 - " + user.getUsername());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // 待审核用户面板
        JPanel pendingPanel = createPendingPanel();
        tabbedPane.addTab("待审核用户", pendingPanel);
        
        // 用户管理面板
        JPanel userManagePanel = createUserManagePanel();
        tabbedPane.addTab("用户管理", userManagePanel);
        
        add(tabbedPane);
    }
    
    private JPanel createPendingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 表格
        String[] columns = {"ID", "用户名", "角色", "状态", "注册时间"};
        pendingTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        pendingTable = new JTable(pendingTableModel);
        JScrollPane scrollPane = new JScrollPane(pendingTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton approveButton = new JButton("批准");
        JButton rejectButton = new JButton("拒绝");
        JButton refreshButton = new JButton("刷新");
        
        approveButton.addActionListener(e -> approveUser());
        rejectButton.addActionListener(e -> rejectUser());
        refreshButton.addActionListener(e -> loadPendingUsers());
        
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createUserManagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 表格
        String[] columns = {"ID", "用户名", "角色", "状态", "注册时间"};
        userTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton disableButton = new JButton("停用");
        JButton enableButton = new JButton("启用");
        JButton refreshButton = new JButton("刷新");
        
        disableButton.addActionListener(e -> disableUser());
        enableButton.addActionListener(e -> enableUser());
        refreshButton.addActionListener(e -> loadAllUsers());
        
        buttonPanel.add(disableButton);
        buttonPanel.add(enableButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadData() {
        loadPendingUsers();
        loadAllUsers();
    }
    
    private void loadPendingUsers() {
        pendingTableModel.setRowCount(0);
        List<User> users = userDAO.getPendingUsers();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (User user : users) {
            pendingTableModel.addRow(new Object[]{
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStatus(),
                sdf.format(user.getCreateTime())
            });
        }
    }
    
    private void loadAllUsers() {
        userTableModel.setRowCount(0);
        List<User> users = userDAO.getAllNormalUsers();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (User user : users) {
            userTableModel.addRow(new Object[]{
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStatus(),
                sdf.format(user.getCreateTime())
            });
        }
    }
    
    private void approveUser() {
        int selectedRow = pendingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要批准的用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) pendingTableModel.getValueAt(selectedRow, 0);
        String username = (String) pendingTableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "确定要批准用户 " + username + " 的注册申请吗？", 
                "确认", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.updateUserStatus(userId, "ACTIVE")) {
                JOptionPane.showMessageDialog(this, "批准成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadPendingUsers();
                loadAllUsers();
            } else {
                JOptionPane.showMessageDialog(this, "批准失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void rejectUser() {
        int selectedRow = pendingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要拒绝的用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) pendingTableModel.getValueAt(selectedRow, 0);
        String username = (String) pendingTableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "确定要拒绝用户 " + username + " 的注册申请吗？", 
                "确认", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.updateUserStatus(userId, "DISABLED")) {
                JOptionPane.showMessageDialog(this, "拒绝成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadPendingUsers();
            } else {
                JOptionPane.showMessageDialog(this, "拒绝失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void disableUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要停用的用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) userTableModel.getValueAt(selectedRow, 0);
        String username = (String) userTableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "确定要停用用户 " + username + " 吗？", 
                "确认", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.updateUserStatus(userId, "DISABLED")) {
                JOptionPane.showMessageDialog(this, "停用成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadAllUsers();
            } else {
                JOptionPane.showMessageDialog(this, "停用失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void enableUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要启用的用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) userTableModel.getValueAt(selectedRow, 0);
        String username = (String) userTableModel.getValueAt(selectedRow, 1);
        String status = (String) userTableModel.getValueAt(selectedRow, 3);
        
        if ("ACTIVE".equals(status)) {
            JOptionPane.showMessageDialog(this, "该用户已经是启用状态！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "确定要启用用户 " + username + " 吗？", 
                "确认", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.updateUserStatus(userId, "ACTIVE")) {
                JOptionPane.showMessageDialog(this, "启用成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadAllUsers();
            } else {
                JOptionPane.showMessageDialog(this, "启用失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
