package com.university.credit.view.student;

import com.university.credit.model.CreditStandard;
import com.university.credit.service.CreditStandardService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 学生查看认证标准界面
 */
public class StudentStandardsFrame extends JFrame {
    private CreditStandardService standardService;

    private JTable table;
    private DefaultTableModel tableModel;

    public StudentStandardsFrame() {
        this.standardService = new CreditStandardService();
        initComponents();
        loadStandards();
    }

    private void initComponents() {
        setTitle("认证标准查看");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 标题
        JLabel titleLabel = new JLabel("创新学分认证标准", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(new Color(0, 102, 204));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 表格
        String[] columnNames = {"类别", "项目名称", "等级", "学分", "说明"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(240, 240, 240));

        // 设置列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setPreferredWidth(300);

        // 单元格居中显示
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        // 启用排序
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 底部说明
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JLabel noteLabel = new JLabel("提示：单击列标题可排序，点击表格行可查看详细信息");
        noteLabel.setFont(new Font("微软雅黑", Font.ITALIC, 11));
        noteLabel.setForeground(Color.GRAY);
        noteLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        bottomPanel.add(noteLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton closeButton = new JButton("关闭");
        closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        closeButton.setPreferredSize(new Dimension(100, 32));
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadStandards() {
        List<CreditStandard> standards = standardService.getAllStandards();

        // 使用TreeMap按类别分组排序
        Map<String, List<CreditStandard>> groupedStandards = new TreeMap<>();
        for (CreditStandard standard : standards) {
            String category = standard.getCategory();
            if (category == null || category.isEmpty()) {
                category = "未分类";
            }
            groupedStandards.computeIfAbsent(category, k -> new java.util.ArrayList<>()).add(standard);
        }

        // 按类别添加数据
        for (Map.Entry<String, List<CreditStandard>> entry : groupedStandards.entrySet()) {
            String category = entry.getKey();
            List<CreditStandard> items = entry.getValue();

            // 添加类别标题行
            Object[] categoryRow = {
                "【" + category + "】",
                "",
                "",
                "",
                "共 " + items.size() + " 项标准"
            };
            tableModel.addRow(categoryRow);

            // 设置类别行样式
            int rowIndex = tableModel.getRowCount() - 1;
            table.getModel().setValueAt(new CategoryRowRenderer(category), rowIndex, 0);

            // 添加该类别的具体项目
            for (CreditStandard standard : items) {
                Object[] rowData = {
                    "",
                    standard.getItemName(),
                    standard.getLevel() != null ? standard.getLevel() : "",
                    standard.getScore() != null ? standard.getScore().toString() : "",
                    standard.getDescription() != null ? standard.getDescription() : ""
                };
                tableModel.addRow(rowData);
            }
        }

        if (standards.isEmpty()) {
            Object[] emptyRow = {"", "暂无认证标准数据", "", "", ""};
            tableModel.addRow(emptyRow);
        }
    }

    // 内部类用于渲染类别行
    private static class CategoryRowRenderer {
        private String category;

        public CategoryRowRenderer(String category) {
            this.category = category;
        }

        @Override
        public String toString() {
            return "【" + category + "】";
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new StudentStandardsFrame().setVisible(true));
    }
}