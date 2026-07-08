package ui;

import dao.IncomeTypeDAO;
import model.IncomeType;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 收入类型管理面板
 */
public class IncomeTypePanel extends JPanel {
    private User currentUser;
    private IncomeTypeDAO incomeTypeDAO = new IncomeTypeDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    public IncomeTypePanel(User user) {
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
        List<IncomeType> types = incomeTypeDAO.getByUserId(currentUser.getId());
        for (IncomeType type : types) {
            tableModel.addRow(new Object[]{
                    type.getId(),
                    type.getTypeName(),
                    type.getDescription() == null ? "" : type.getDescription()
            });
        }
    }

    private void addRecord() {
        IncomeTypeDialog dialog = new IncomeTypeDialog(null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            IncomeType type = dialog.getIncomeType();
            type.setUserId(currentUser.getId());
            if (incomeTypeDAO.add(type)) {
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

        IncomeType type = new IncomeType(currentUser.getId(), typeName, description);
        type.setId(id);

        IncomeTypeDialog dialog = new IncomeTypeDialog(null, type);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            if (incomeTypeDAO.update(dialog.getIncomeType())) {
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
                "确定要删除类型 " + typeName + " 吗？\n注意：该类型下的收入记录也会被删除！",
                "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (incomeTypeDAO.delete(id, currentUser.getId())) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！可能存在关联记录。", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
