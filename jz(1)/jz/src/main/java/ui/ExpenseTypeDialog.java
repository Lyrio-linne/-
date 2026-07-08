package ui;

import model.ExpenseType;

import javax.swing.*;
import java.awt.*;

/**
 * 支出类型添加/编辑对话框
 */
public class ExpenseTypeDialog extends JDialog {
    private JTextField typeNameField;
    private JTextField descriptionField;
    
    private ExpenseType expenseType;
    private boolean confirmed = false;
    
    /**
     * 添加模式
     */
    public ExpenseTypeDialog(JFrame parent) {
        this(parent, null);
    }
    
    /**
     * 编辑模式
     */
    public ExpenseTypeDialog(JFrame parent, ExpenseType expenseType) {
        super(parent, expenseType == null ? "添加支出类型" : "编辑支出类型", true);
        this.expenseType = expenseType == null ? new ExpenseType() : expenseType;
        
        setSize(380, 220);
        setLocationRelativeTo(parent);
        initComponents();
        
        if (expenseType != null) {
            fillForm();
        }
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 类型名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("类型名称:"), gbc);
        
        typeNameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(typeNameField, gbc);
        
        // 描述
        gbc.gridx = 0;
        gbc.gridy = 1;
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
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
    }
    
    private void fillForm() {
        typeNameField.setText(expenseType.getTypeName() == null ? "" : expenseType.getTypeName());
        descriptionField.setText(expenseType.getDescription() == null ? "" : expenseType.getDescription());
    }
    
    private void onOk() {
        String typeName = typeNameField.getText().trim();
        if (typeName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入类型名称！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (typeName.length() > 50) {
            JOptionPane.showMessageDialog(this, "类型名称不能超过50个字符！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        expenseType.setTypeName(typeName);
        expenseType.setDescription(descriptionField.getText().trim());
        
        confirmed = true;
        dispose();
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public ExpenseType getExpenseType() {
        return expenseType;
    }
}
