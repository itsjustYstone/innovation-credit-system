package com.university.credit.view.admin;

import com.university.credit.model.CreditApplication;
import com.university.credit.model.Student;
import com.university.credit.service.CreditApplicationService;
import com.university.credit.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学分统计窗口
 */
public class AdminStatisticsFrame extends JFrame {
    private JTable statsTable;
    private DefaultTableModel tableModel;
    private CreditApplicationService applicationService;
    private StudentService studentService;

    private JComboBox<String> statusCombo;
    private JComboBox<String> gradeCombo;
    private JLabel totalLabel;
    private JLabel approvedLabel;
    private JLabel pendingLabel;
    private JLabel rejectedLabel;
    private JLabel avgScoreLabel;

    public AdminStatisticsFrame() {
        applicationService = new CreditApplicationService();
        studentService = new StudentService();
        initComponents();
        loadStatistics();
    }

    private void initComponents() {
        setTitle("学分统计");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 顶部筛选面板
        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        JLabel filterLabel = new JLabel("筛选条件：");
        filterLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        filterPanel.add(filterLabel);

        filterPanel.add(new JLabel("状态："));
        statusCombo = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已驳回"});
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        statusCombo.setPreferredSize(new Dimension(100, 28));
        statusCombo.addActionListener(e -> loadStatistics());
        filterPanel.add(statusCombo);

        filterPanel.add(new JLabel("年级："));
        gradeCombo = new JComboBox<>(new String[]{"全部", "2020级", "2021级", "2022级", "2023级", "2024级"});
        gradeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        gradeCombo.setPreferredSize(new Dimension(100, 28));
        gradeCombo.addActionListener(e -> loadStatistics());
        filterPanel.add(gradeCombo);

        JButton refreshButton = new JButton("刷新");
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        refreshButton.setPreferredSize(new Dimension(80, 28));
        refreshButton.addActionListener(e -> loadStatistics());
        filterPanel.add(refreshButton);

        JButton exportButton = new JButton("导出CSV");
        exportButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        exportButton.setPreferredSize(new Dimension(100, 28));
        exportButton.addActionListener(e -> exportToCSV());
        filterPanel.add(exportButton);

        add(filterPanel, BorderLayout.NORTH);

        // 统计表格
        String[] columnNames = {"学号", "姓名", "年级", "申请数量", "已通过数量", "已驳回数量", "累计学分", "平均学分"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        statsTable = new JTable(tableModel);
        statsTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        statsTable.setRowHeight(28);
        statsTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        statsTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(statsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        // 底部统计信息面板
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 30, 10));
        summaryPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        totalLabel = new JLabel("总学生数：0");
        totalLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        summaryPanel.add(totalLabel);

        approvedLabel = new JLabel("有申请记录学生：0");
        approvedLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        summaryPanel.add(approvedLabel);

        pendingLabel = new JLabel("待审核申请：0");
        pendingLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        summaryPanel.add(pendingLabel);

        rejectedLabel = new JLabel("已驳回申请：0");
        rejectedLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        summaryPanel.add(rejectedLabel);

        avgScoreLabel = new JLabel("全校平均学分：0.00");
        avgScoreLabel.setFont(new Font("微软雅黑", Font.BOLD, 13));
        avgScoreLabel.setForeground(new Color(0, 102, 204));
        summaryPanel.add(avgScoreLabel);

        add(summaryPanel, BorderLayout.SOUTH);
    }

    private void loadStatistics() {
        tableModel.setRowCount(0);

        String selectedStatus = (String) statusCombo.getSelectedItem();
        String selectedGrade = (String) gradeCombo.getSelectedItem();

        List<Student> allStudents = studentService.getAllStudents();
        List<CreditApplication> allApplications = applicationService.getAllApplications();

        Map<Integer, StudentStats> statsMap = new HashMap<>();

        // 初始化所有学生统计
        if (allStudents != null) {
            for (Student student : allStudents) {
                StudentStats stats = new StudentStats();
                stats.studentNumber = student.getStudentNumber();
                stats.studentName = student.getStudentName();
                stats.grade = student.getGrade();
                statsMap.put(student.getUserId(), stats);
            }
        }

        int totalApplications = 0;
        int pendingCount = 0;
        int rejectedCount = 0;
        double totalScore = 0;
        int studentWithApplications = 0;

        // 统计申请数据
        if (allApplications != null) {
            for (CreditApplication app : allApplications) {
                StudentStats stats = statsMap.get(app.getStudentId());
                if (stats == null) continue;

                totalApplications++;

                if ("PENDING".equals(app.getStatus())) {
                    stats.pendingCount++;
                    pendingCount++;
                } else if ("APPROVED".equals(app.getStatus())) {
                    stats.approvedCount++;
                    stats.totalScore += app.getTotalApprovedScore() != null ? app.getTotalApprovedScore() : 0;
                    totalScore += app.getTotalApprovedScore() != null ? app.getTotalApprovedScore() : 0;
                    studentWithApplications++;
                } else if ("REJECTED".equals(app.getStatus())) {
                    stats.rejectedCount++;
                    rejectedCount++;
                }
            }
        }

        // 筛选并添加数据到表格
        for (Map.Entry<Integer, StudentStats> entry : statsMap.entrySet()) {
            StudentStats stats = entry.getValue();

            // 应用筛选
            if (!"全部".equals(selectedGrade) && !selectedGrade.equals(stats.grade)) {
                continue;
            }

            // 计算平均学分（已通过申请）
            double avgScore = stats.approvedCount > 0 ? stats.totalScore / stats.approvedCount : 0;

            // 按状态筛选
            boolean show = true;
            if (!"全部".equals(selectedStatus)) {
                show = false;
                if ("待审核".equals(selectedStatus) && stats.pendingCount > 0) {
                    show = true;
                } else if ("已通过".equals(selectedStatus) && stats.approvedCount > 0) {
                    show = true;
                } else if ("已驳回".equals(selectedStatus) && stats.rejectedCount > 0) {
                    show = true;
                }
            }

            if (show) {
                tableModel.addRow(new Object[]{
                        stats.studentNumber,
                        stats.studentName,
                        stats.grade,
                        stats.pendingCount + stats.approvedCount + stats.rejectedCount,
                        stats.approvedCount,
                        stats.rejectedCount,
                        String.format("%.2f", stats.totalScore),
                        String.format("%.2f", avgScore)
                });
            }
        }

        // 更新汇总信息
        int totalStudentCount = statsMap.size();
        totalLabel.setText("总学生数：" + totalStudentCount);
        approvedLabel.setText("有申请记录学生：" + studentWithApplications);
        pendingLabel.setText("待审核申请：" + pendingCount);
        rejectedLabel.setText("已驳回申请：" + rejectedCount);

        double avgAllScore = studentWithApplications > 0 ? totalScore / studentWithApplications : 0;
        avgScoreLabel.setText("全校平均学分：" + String.format("%.2f", avgAllScore));
    }

    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出学分统计");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV文件(*.csv)", "csv"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("文本文件(*.txt)", "txt"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String filePath = file.getAbsolutePath();

            if (!filePath.endsWith(".csv") && !filePath.endsWith(".txt")) {
                filePath += ".csv";
                file = new File(filePath);
            }

            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                // 写入标题
                writer.println("学号,姓名,年级,申请数量,已通过数量,已驳回数量,累计学分,平均学分");

                // 写入数据
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    StringBuilder sb = new StringBuilder();
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        if (j > 0) sb.append(",");
                        sb.append(tableModel.getValueAt(i, j));
                    }
                    writer.println(sb.toString());
                }

                // 写入汇总信息
                writer.println();
                writer.println("汇总信息：");
                writer.println(totalLabel.getText());
                writer.println(approvedLabel.getText());
                writer.println(pendingLabel.getText());
                writer.println(rejectedLabel.getText());
                writer.println(avgScoreLabel.getText());

                JOptionPane.showMessageDialog(this, "导出成功！\n文件路径：" + filePath, "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "导出失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static class StudentStats {
        String studentNumber;
        String studentName;
        String grade;
        int pendingCount = 0;
        int approvedCount = 0;
        int rejectedCount = 0;
        double totalScore = 0;
    }
}