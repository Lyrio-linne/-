package ui;

import model.User;
import service.StatisticsService;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 统计与导出面板
 */
public class StatisticsPanel extends JPanel {
    private User currentUser;
    private StatisticsService statisticsService = new StatisticsService();

    private JTextField startDateField;
    private JTextField endDateField;
    private JRadioButton dayRadio;
    private JRadioButton monthRadio;
    private JRadioButton yearRadio;
    private JTextArea resultArea;

    public StatisticsPanel(User user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(5, 5));

        JPanel conditionPanel = createConditionPanel();
        add(conditionPanel, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        JPanel exportPanel = createExportPanel();
        add(exportPanel, BorderLayout.SOUTH);
    }

    private JPanel createConditionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("查询条件"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("开始日期(yyyy-MM-dd):"), gbc);
        startDateField = new JTextField(10);
        gbc.gridx = 1;
        panel.add(startDateField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("结束日期(yyyy-MM-dd):"), gbc);
        endDateField = new JTextField(10);
        gbc.gridx = 3;
        panel.add(endDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("分组方式:"), gbc);

        dayRadio = new JRadioButton("按天", false);
        monthRadio = new JRadioButton("按月", true);
        yearRadio = new JRadioButton("按年", false);
        ButtonGroup group = new ButtonGroup();
        group.add(dayRadio);
        group.add(monthRadio);
        group.add(yearRadio);

        gbc.gridx = 1;
        panel.add(dayRadio, gbc);
        gbc.gridx = 2;
        panel.add(monthRadio, gbc);
        gbc.gridx = 3;
        panel.add(yearRadio, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton incomeByTimeButton = new JButton("收入(按时间)");
        JButton expenseByTimeButton = new JButton("支出(按时间)");
        JButton incomeByTypeButton = new JButton("收入(按类型)");
        JButton expenseByTypeButton = new JButton("支出(按类型)");

        incomeByTimeButton.addActionListener(e -> showIncomeByTime());
        expenseByTimeButton.addActionListener(e -> showExpenseByTime());
        incomeByTypeButton.addActionListener(e -> showIncomeByType());
        expenseByTypeButton.addActionListener(e -> showExpenseByType());

        buttonPanel.add(incomeByTimeButton);
        buttonPanel.add(expenseByTimeButton);
        buttonPanel.add(incomeByTypeButton);
        buttonPanel.add(expenseByTypeButton);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 4;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createExportPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("数据导出"));

        JButton exportIncomeButton = new JButton("导出收入(CSV)");
        JButton exportExpenseButton = new JButton("导出支出(CSV)");

        exportIncomeButton.addActionListener(e -> exportIncome());
        exportExpenseButton.addActionListener(e -> exportExpense());

        panel.add(exportIncomeButton);
        panel.add(exportExpenseButton);

        return panel;
    }

    private String getGroupBy() {
        if (dayRadio.isSelected()) {
            return "day";
        } else if (yearRadio.isSelected()) {
            return "year";
        }
        return "month";
    }

    private Date[] parseDateRange() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date startDate = null;
            Date endDate = null;
            String startText = startDateField.getText().trim();
            String endText = endDateField.getText().trim();
            if (!startText.isEmpty()) {
                startDate = sdf.parse(startText);
            }
            if (!endText.isEmpty()) {
                endDate = sdf.parse(endText);
            }
            return new Date[]{startDate, endDate};
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "日期格式不正确，应为 yyyy-MM-dd！", "错误", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void showIncomeByTime() {
        Date[] range = parseDateRange();
        if (range == null) return;
        Map<String, BigDecimal> stats = statisticsService.statisticsIncome(currentUser.getId(), range[0], range[1], getGroupBy());
        StringBuilder sb = new StringBuilder();
        sb.append("========== 收入统计(按时间) ==========\n");
        sb.append(String.format("%-15s %s%n", "时间", "金额"));
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entry : stats.entrySet()) {
            sb.append(String.format("%-15s %s%n", entry.getKey(), entry.getValue()));
            total = total.add(entry.getValue());
        }
        sb.append("--------------------------------------\n");
        sb.append(String.format("%-15s %s%n", "合计", total));
        resultArea.setText(sb.toString());
    }

    private void showExpenseByTime() {
        Date[] range = parseDateRange();
        if (range == null) return;
        Map<String, BigDecimal> stats = statisticsService.statisticsExpense(currentUser.getId(), range[0], range[1], getGroupBy());
        StringBuilder sb = new StringBuilder();
        sb.append("========== 支出统计(按时间) ==========\n");
        sb.append(String.format("%-15s %s%n", "时间", "金额"));
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entry : stats.entrySet()) {
            sb.append(String.format("%-15s %s%n", entry.getKey(), entry.getValue()));
            total = total.add(entry.getValue());
        }
        sb.append("--------------------------------------\n");
        sb.append(String.format("%-15s %s%n", "合计", total));
        resultArea.setText(sb.toString());
    }

    private void showIncomeByType() {
        Date[] range = parseDateRange();
        if (range == null) return;
        Map<String, BigDecimal> stats = statisticsService.statisticsIncomeByType(currentUser.getId(), range[0], range[1]);
        StringBuilder sb = new StringBuilder();
        sb.append("========== 收入统计(按类型) ==========\n");
        sb.append(String.format("%-15s %s%n", "类型", "金额"));
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entry : stats.entrySet()) {
            String key = entry.getKey() == null ? "(未分类)" : entry.getKey();
            sb.append(String.format("%-15s %s%n", key, entry.getValue()));
            total = total.add(entry.getValue());
        }
        sb.append("--------------------------------------\n");
        sb.append(String.format("%-15s %s%n", "合计", total));
        resultArea.setText(sb.toString());
    }

    private void showExpenseByType() {
        Date[] range = parseDateRange();
        if (range == null) return;
        Map<String, BigDecimal> stats = statisticsService.statisticsExpenseByType(currentUser.getId(), range[0], range[1]);
        StringBuilder sb = new StringBuilder();
        sb.append("========== 支出统计(按类型) ==========\n");
        sb.append(String.format("%-15s %s%n", "类型", "金额"));
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entry : stats.entrySet()) {
            String key = entry.getKey() == null ? "(未分类)" : entry.getKey();
            sb.append(String.format("%-15s %s%n", key, entry.getValue()));
            total = total.add(entry.getValue());
        }
        sb.append("--------------------------------------\n");
        sb.append(String.format("%-15s %s%n", "合计", total));
        resultArea.setText(sb.toString());
    }

    private JFrame getFrame() {
        Window w = SwingUtilities.getWindowAncestor(this);
        return w instanceof JFrame ? (JFrame) w : null;
    }

    private void exportIncome() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存收入数据");
        fileChooser.setSelectedFile(new File("income.csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV文件 (*.csv)", "csv"));
        if (fileChooser.showSaveDialog(getFrame()) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String filePath = ensureCsvExtension(fileChooser.getSelectedFile().getAbsolutePath());
        if (statisticsService.exportIncome(currentUser.getId(), filePath)) {
            JOptionPane.showMessageDialog(this, "导出成功！\n" + filePath, "成功", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "导出失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportExpense() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存支出数据");
        fileChooser.setSelectedFile(new File("expense.csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV文件 (*.csv)", "csv"));
        if (fileChooser.showSaveDialog(getFrame()) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String filePath = ensureCsvExtension(fileChooser.getSelectedFile().getAbsolutePath());
        if (statisticsService.exportExpense(currentUser.getId(), filePath)) {
            JOptionPane.showMessageDialog(this, "导出成功！\n" + filePath, "成功", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "导出失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String ensureCsvExtension(String path) {
        if (!path.toLowerCase().endsWith(".csv")) {
            return path + ".csv";
        }
        return path;
    }
}
