package ui;

import dao.IncomeTypeDAO;
import model.Income;
import model.IncomeType;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 收入记录添加/编辑对话框
 */
public class IncomeDialog extends JDialog {
    private JComboBox<IncomeType> typeCombo;
    private JTextField amountField;
    private JTextField dateField;
    private JTextField descriptionField;
    
    private IncomeTypeDAO incomeTypeDAO = new IncomeTypeDAO();
    private Income income;
    private int userId;
    private boolean confirmed = false;
    
    /**
     * 添加模式
     */
    public IncomeDialog(JFrame parent, int userId) {
        this(parent, userId, null);
    }
    
    /**
     * 编辑模式
     */
    public IncomeDialog(JFrame parent, int userId, Income income) {
        super(parent, income == null ? "添加收入记录" : "编辑收入记录", true);
        this.userId = userId;
        this.income = income == null ? new Income() : income;
        
        setSize(400, 280);
        setLocationRelativeTo(parent);
        initComponents();
        
        if (income != null) {
            fillForm();
        }
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 收入类型
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("收入类型:"), gbc);
        
        typeCombo = new JComboBox<>();
        loadTypes();
        typeCombo.setPreferredSize(new Dimension(180, 25));
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(typeCombo, gbc);
        
        // 金额
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("金额:"), gbc);
        
        amountField = new JTextField(15);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(amountField, gbc);
        
        // 日期
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("日期(yyyy-MM-dd):"), gbc);
        
        dateField = new JTextField(15);
        dateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(dateField, gbc);
        
        // 描述
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("描述:"), gbc);
        
        descriptionField = new JTextField(15);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(descriptionField, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton okButton = new JButton("确定");
        JButton cancelButton = new JButton("取消");
        
        okButton.addActionListener(e -> onOk());
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
    }
    
    private void loadTypes() {
        List<IncomeType> types = incomeTypeDAO.getByUserId(userId);
        for (IncomeType type : types) {
            typeCombo.addItem(type);
        }
    }
    
    private void fillForm() {
        for (int i = 0; i < typeCombo.getItemCount(); i++) {
            IncomeType type = typeCombo.getItemAt(i);
            if (type.getId() == income.getTypeId()) {
                typeCombo.setSelectedIndex(i);
                break;
            }
        }
        amountField.setText(income.getAmount() == null ? "" : income.getAmount().toPlainString());
        if (income.getIncomeDate() != null) {
            dateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(income.getIncomeDate()));
        }
        descriptionField.setText(income.getDescription() == null ? "" : income.getDescription());
    }
    
    private void onOk() {
        IncomeType selectedType = (IncomeType) typeCombo.getSelectedItem();
        if (selectedType == null) {
            JOptionPane.showMessageDialog(this, "请选择收入类型！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String amountText = amountField.getText().trim();
        if (amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入金额！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "金额必须大于0！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "金额格式不正确！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Date date;
        try {
            date = new SimpleDateFormat("yyyy-MM-dd").parse(dateField.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "日期格式不正确，应为 yyyy-MM-dd！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        income.setUserId(userId);
        income.setTypeId(selectedType.getId());
        income.setAmount(amount);
        income.setIncomeDate(date);
        income.setDescription(descriptionField.getText().trim());
        
        confirmed = true;
        dispose();
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Income getIncome() {
        return income;
    }
}
