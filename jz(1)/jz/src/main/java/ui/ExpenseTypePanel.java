package ui;

import dao.ExpenseTypeDAO;
import model.ExpenseType;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 支出类型管理面板
 */
public class ExpenseTypePanel extends JPanel {
    private User currentUser;
    private ExpenseTypeDAO expenseTypeDAO = new ExpenseTypeDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    public ExpenseTypePanel(User user) {
        this.currentUser = user;
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        String[] columns = {"ID", "类型名称", "描述"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("添加");
        JButton editButton = new JButton("修改");
        JButton deleteButton = new JButton("删除");
        JButton refreshButton = new JButton("刷新");

        addButton.addActionListener(e -> addRecord());
        editButton.addActionListener(e -> editRecord());
        deleteButton.addActionListener(e -> deleteRecord());
        refreshButton.addActionListener(e -> loadData());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void loadData() {
        tableModel.setRowCount(0);
        List<ExpenseType> types = expenseTypeDAO.getByUserId(currentUser.getId());
        for (ExpenseType type : types) {
            tableModel.addRow(new Object[]{
                    type.getId(),
                    type.getTypeName(),
                    type.getDescription() == null ? "" : type.getDescription()
            });
        }
    }

    private void addRecord() {
        ExpenseTypeDialog dialog = new ExpenseTypeDialog(null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            ExpenseType type = dialog.getExpenseType();
            type.setUserId(currentUser.getId());
            if (expenseTypeDAO.add(type)) {
                JOptionPane.showMessageDialog(this, "添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editRecord() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要修改的类型！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object idObj = tableModel.getValueAt(selectedRow, 0);
        if (idObj == null) {
            JOptionPane.showMessageDialog(this, "请选择有效的记录行！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) idObj;
        String typeName = (String) tableModel.getValueAt(selectedRow, 1);
        String description = (String) tableModel.getValueAt(selectedRow, 2);

        ExpenseType type = new ExpenseType(currentUser.getId(), typeName, description);
        type.setId(id);

        ExpenseTypeDialog dialog = new ExpenseTypeDialog(null, type);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            if (expenseTypeDAO.update(dialog.getExpenseType())) {
                JOptionPane.showMessageDialog(this, "修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteRecord() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的类型！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object idObj = tableModel.getValueAt(selectedRow, 0);
        if (idObj == null) {
            JOptionPane.showMessageDialog(this, "请选择有效的记录行！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) idObj;
        String typeName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除类型 " + typeName + " 吗？\n注意：该类型下的支出记录也会被删除！",
                "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (expenseTypeDAO.delete(id, currentUser.getId())) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！可能存在关联记录。", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
