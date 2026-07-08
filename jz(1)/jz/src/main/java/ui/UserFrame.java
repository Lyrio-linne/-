package ui;

import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * 普通用户主界面
 */
public class UserFrame extends JFrame {
    private User currentUser;
    private IncomePanel incomePanel;
    private ExpensePanel expensePanel;

    public UserFrame(User user) {
        this.currentUser = user;
        setTitle("在线记账系统 - " + user.getUsername());
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JTabbedPane tabbedPane = new JTabbedPane();

        incomePanel = new IncomePanel(currentUser);
        tabbedPane.addTab("收入管理", incomePanel);

        expensePanel = new ExpensePanel(currentUser);
        tabbedPane.addTab("支出管理", expensePanel);

        tabbedPane.addTab("收入类型", new IncomeTypePanel(currentUser));
        tabbedPane.addTab("支出类型", new ExpenseTypePanel(currentUser));
        tabbedPane.addTab("统计与导出", new StatisticsPanel(currentUser));

        // 切换到收入/支出标签时自动刷新数据
        tabbedPane.addChangeListener(e -> {
            Component sel = tabbedPane.getSelectedComponent();
            if (sel == incomePanel) {
                incomePanel.loadData();
            } else if (sel == expensePanel) {
                expensePanel.loadData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        // 顶部用户信息栏
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(new JLabel("当前用户: " + currentUser.getUsername() + "   "));
        JButton logoutButton = new JButton("退出登录");
        logoutButton.addActionListener(e -> logout());
        topPanel.add(logoutButton);
        add(topPanel, BorderLayout.NORTH);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要退出登录吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}
