package ui;

import dao.IncomeDAO;
import dao.IncomeTypeDAO;
import model.Income;
import model.IncomeType;
import model.User;
import util.BigDecimalHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 收入管理面板
 */
public class IncomePanel extends JPanel {
    private User currentUser;
    private IncomeDAO incomeDAO = new IncomeDAO();
    private IncomeTypeDAO incomeTypeDAO = new IncomeTypeDAO();

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> typeFilterCombo;
    private JTextField startDateField;
    private JTextField endDateField;
    private JTextField minAmountField;
    private JTextField maxAmountField;

    public IncomePanel(User user) {
        this.currentUser = user;
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBorder(BorderFactory.createTitledBorder("查询条件"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        searchPanel.add(new JLabel("类型:"), gbc);
        typeFilterCombo = new JComboBox<>();
        typeFilterCombo.addItem("全部");
        gbc.gridx = 1;
        searchPanel.add(typeFilterCombo, gbc);

        gbc.gridx = 2;
        searchPanel.add(new JLabel("起始日期:"), gbc);
        startDateField = new JTextField(10);
        gbc.gridx = 3;
        searchPanel.add(startDateField, gbc);

        gbc.gridx = 4;
        searchPanel.add(new JLabel("结束日期:"), gbc);
        endDateField = new JTextField(10);
        gbc.gridx = 5;
        searchPanel.add(endDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        searchPanel.add(new JLabel("最小金额:"), gbc);
        minAmountField = new JTextField(8);
        gbc.gridx = 1;
        searchPanel.add(minAmountField, gbc);

        gbc.gridx = 2;
        searchPanel.add(new JLabel("最大金额:"), gbc);
        maxAmountField = new JTextField(8);
        gbc.gridx = 3;
        searchPanel.add(maxAmountField, gbc);

        JButton searchButton = new JButton("查询");
        JButton resetButton = new JButton("重置");
        searchButton.addActionListener(e -> search());
        resetButton.addActionListener(e -> { resetFilter(); loadData(); });
        gbc.gridx = 4;
        searchPanel.add(searchButton, gbc);
        gbc.gridx = 5;
        searchPanel.add(resetButton, gbc);

        add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "类型", "金额", "日期", "描述"};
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

    private void loadTypeFilter() {
        typeFilterCombo.removeAllItems();
        typeFilterCombo.addItem("全部");
        List<IncomeType> types = incomeTypeDAO.getByUserId(currentUser.getId());
        for (IncomeType type : types) {
            typeFilterCombo.addItem(type.getTypeName());
        }
    }

    private void resetFilter() {
        typeFilterCombo.setSelectedIndex(0);
        startDateField.setText("");
        endDateField.setText("");
        minAmountField.setText("");
        maxAmountField.setText("");
    }

    private Integer getSelectedTypeId() {
        int idx = typeFilterCombo.getSelectedIndex();
        if (idx <= 0) return null;
        List<IncomeType> types = incomeTypeDAO.getByUserId(currentUser.getId());
        if (idx - 1 < types.size()) {
            return types.get(idx - 1).getId();
        }
        return null;
    }

    private Date parseDateSafe(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(text.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Double parseDoubleSafe(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return Double.parseDouble(text.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public void loadData() {
        loadTypeFilter();
        tableModel.setRowCount(0);
        List<Income> list = incomeDAO.getByUserId(currentUser.getId());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        BigDecimalHelper total = new BigDecimalHelper();
        for (Income item : list) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTypeName() == null ? "" : item.getTypeName(),
                    item.getAmount(),
                    item.getIncomeDate() == null ? "" : sdf.format(item.getIncomeDate()),
                    item.getDescription() == null ? "" : item.getDescription()
            });
            total.add(item.getAmount());
        }
        tableModel.addRow(new Object[]{"", "合计", total.getValue(), "", ""});
    }

    private void fillTable(List<Income> list) {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        BigDecimalHelper total = new BigDecimalHelper();
        for (Income item : list) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTypeName() == null ? "" : item.getTypeName(),
                    item.getAmount(),
                    item.getIncomeDate() == null ? "" : sdf.format(item.getIncomeDate()),
                    item.getDescription() == null ? "" : item.getDescription()
            });
            total.add(item.getAmount());
        }
        tableModel.addRow(new Object[]{"", "合计", total.getValue(), "", ""});
    }

    private void search() {
        Integer typeId = getSelectedTypeId();
        Date startDate = parseDateSafe(startDateField.getText());
        Date endDate = parseDateSafe(endDateField.getText());
        Double minAmount = parseDoubleSafe(minAmountField.getText());
        Double maxAmount = parseDoubleSafe(maxAmountField.getText());

        if (!startDateField.getText().trim().isEmpty() && startDate == null) {
            JOptionPane.showMessageDialog(this, "起始日期格式不正确！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!endDateField.getText().trim().isEmpty() && endDate == null) {
            JOptionPane.showMessageDialog(this, "结束日期格式不正确！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!minAmountField.getText().trim().isEmpty() && minAmount == null) {
            JOptionPane.showMessageDialog(this, "最小金额格式不正确！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!maxAmountField.getText().trim().isEmpty() && maxAmount == null) {
            JOptionPane.showMessageDialog(this, "最大金额格式不正确！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Income> list = incomeDAO.search(currentUser.getId(), typeId, startDate, endDate, minAmount, maxAmount);
        fillTable(list);
    }

    private void addRecord() {
        List<IncomeType> types = incomeTypeDAO.getByUserId(currentUser.getId());
        if (types.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先添加收入类型！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        IncomeDialog dialog = new IncomeDialog(null, currentUser.getId());
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            if (incomeDAO.add(dialog.getIncome())) {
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
            JOptionPane.showMessageDialog(this, "请选择要修改的记录！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object idObj = tableModel.getValueAt(selectedRow, 0);
        if (idObj == null || "".equals(idObj.toString())) {
            JOptionPane.showMessageDialog(this, "请选择有效的记录行！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idObj.toString());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请选择有效的记录行！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Income target = null;
        for (Income i : incomeDAO.getByUserId(currentUser.getId())) {
            if (i.getId() == id) {
                target = i;
                break;
            }
        }
        if (target == null) {
            JOptionPane.showMessageDialog(this, "未找到该记录！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        IncomeDialog dialog = new IncomeDialog(null, currentUser.getId(), target);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            if (incomeDAO.update(dialog.getIncome())) {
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
            JOptionPane.showMessageDialog(this, "请选择要删除的记录！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object idObj = tableModel.getValueAt(selectedRow, 0);
        if (idObj == null || "".equals(idObj.toString())) {
            JOptionPane.showMessageDialog(this, "请选择有效的记录行！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idObj.toString());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请选择有效的记录行！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除该收入记录吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (incomeDAO.delete(id, currentUser.getId())) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
