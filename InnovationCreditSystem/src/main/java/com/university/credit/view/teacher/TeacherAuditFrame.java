package com.university.credit.view.teacher;

import com.university.credit.model.CreditApplication;
import com.university.credit.model.CreditItem;
import com.university.credit.model.Student;
import com.university.credit.model.Teacher;
import com.university.credit.model.User;
import com.university.credit.service.CreditApplicationService;
import com.university.credit.service.StudentService;
import com.university.credit.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Vector;

/**
 * 教师审核学分界面
 */
public class TeacherAuditFrame extends JFrame {
    private User user;
    private Teacher teacher;
    private StudentService studentService;
    private CreditApplicationService applicationService;

    private JComboBox<String> gradeComboBox;
    private JComboBox<String> collegeComboBox;
    private JTextField nameField;
    private JTextField studentNumberField;
    private JButton searchButton;

    private JTable applicationTable;
    private DefaultTableModel applicationTableModel;

    private JPanel detailPanel;
    private JTable itemTable;
    private DefaultTableModel itemTableModel;
    private JTextField totalScoreField;
    private JTextField finalGradeField;
    private JButton submitButton;
    private JButton resetButton;

    private CreditApplication currentApplication;

    public TeacherAuditFrame(User user, Teacher teacher) {
        this.user = user;
        this.teacher = teacher;
        this.studentService = new StudentService();
        this.applicationService = new CreditApplicationService();

        initComponents();
        loadAllApplications();
    }

    public TeacherAuditFrame(User user, Teacher teacher, Integer applicationId) {
        this.user = user;
        this.teacher = teacher;
        this.studentService = new StudentService();
        this.applicationService = new CreditApplicationService();

        initComponents();
        if (applicationId != null) {
            CreditApplication app = applicationService.getApplicationById(applicationId);
            if (app != null && app.getTeacherId().equals(teacher.getId())) {
                selectApplication(app);
            }
        }
        loadAllApplications();
    }

    private void initComponents() {
        setTitle("创新学分认证系统 - 审核学分");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 顶部查询面板
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new GridBagLayout());
        searchPanel.setBorder(BorderFactory.createTitledBorder("查询条件"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 年级
        gbc.gridx = 0;
        gbc.gridy = 0;
        searchPanel.add(new JLabel("年级:"), gbc);
        gbc.gridx = 1;
        gradeComboBox = new JComboBox<>(new String[]{"全部", "2020", "2021", "2022", "2023", "2024", "2025"});
        gradeComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        gradeComboBox.setPreferredSize(new Dimension(150, 28));
        searchPanel.add(gradeComboBox, gbc);

        // 学院
        gbc.gridx = 2;
        searchPanel.add(new JLabel("学院:"), gbc);
        gbc.gridx = 3;
        collegeComboBox = new JComboBox<>(new String[]{"全部", "计算机学院", "信息工程学院", "机械工程学院", "经济管理学院", "文法学院"});
        collegeComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        collegeComboBox.setPreferredSize(new Dimension(150, 28));
        searchPanel.add(collegeComboBox, gbc);

        // 姓名
        gbc.gridx = 4;
        searchPanel.add(new JLabel("姓名:"), gbc);
        gbc.gridx = 5;
        nameField = new JTextField(12);
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchPanel.add(nameField, gbc);

        // 学号
        gbc.gridx = 0;
        gbc.gridy = 1;
        searchPanel.add(new JLabel("学号:"), gbc);
        gbc.gridx = 1;
        studentNumberField = new JTextField(12);
        studentNumberField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchPanel.add(studentNumberField, gbc);

        // 查询按钮
        gbc.gridx = 2;
        gbc.gridy = 1;
        searchButton = new JButton("查询");
        searchButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchButton.setPreferredSize(new Dimension(100, 32));
        searchButton.addActionListener(e -> doSearch());
        searchPanel.add(searchButton, gbc);

        JButton clearButton = new JButton("清空");
        clearButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        clearButton.setPreferredSize(new Dimension(100, 32));
        clearButton.addActionListener(e -> clearSearch());
        searchPanel.add(clearButton, gbc);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // 中间面板 - 申请列表
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("学分申请列表"));

        String[] columnNames = {"申请ID", "学号", "学生姓名", "年级", "学院", "申请日期", "申请总分", "状态"};
        applicationTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationTable = new JTable(applicationTableModel);
        applicationTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        applicationTable.setRowHeight(25);
        applicationTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        JScrollPane scrollPane = new JScrollPane(applicationTable);
        listPanel.add(scrollPane, BorderLayout.CENTER);

        // 表格行选择事件
        applicationTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = applicationTable.getSelectedRow();
                    if (row >= 0) {
                        Integer appId = (Integer) applicationTable.getValueAt(row, 0);
                        CreditApplication app = applicationService.getApplicationById(appId);
                        if (app != null) {
                            selectApplication(app);
                        }
                    }
                } else {
                    int row = applicationTable.getSelectedRow();
                    if (row >= 0) {
                        Integer appId = (Integer) applicationTable.getValueAt(row, 0);
                        CreditApplication app = applicationService.getApplicationById(appId);
                        if (app != null) {
                            selectApplication(app);
                        }
                    }
                }
            }
        });

        mainPanel.add(listPanel, BorderLayout.CENTER);

        // 右侧详细审核面板
        detailPanel = new JPanel();
        detailPanel.setLayout(new BorderLayout(5, 5));
        detailPanel.setBorder(BorderFactory.createTitledBorder("学分明细与审核"));
        detailPanel.setPreferredSize(new Dimension(500, 0));

        // 申请信息
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        infoPanel.add(new JLabel("申请编号:"), gbc);
        gbc.gridx = 1;
        JLabel appNumberLabel = new JLabel("-");
        appNumberLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        infoPanel.add(appNumberLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        infoPanel.add(new JLabel("学生姓名:"), gbc);
        gbc.gridx = 1;
        JLabel studentNameLabel = new JLabel("-");
        studentNameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        infoPanel.add(studentNameLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        infoPanel.add(new JLabel("申请日期:"), gbc);
        gbc.gridx = 1;
        JLabel applyDateLabel = new JLabel("-");
        applyDateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        infoPanel.add(applyDateLabel, gbc);

        // 学分明细表格
        JPanel itemPanel = new JPanel();
        itemPanel.setLayout(new BorderLayout());
        itemPanel.setBorder(BorderFactory.createTitledBorder("学分明细"));

        String[] itemColumns = {"类别", "项目名称", "申报学分", "认定学分", "材料路径"};
        itemTableModel = new DefaultTableModel(itemColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // 只有认定学分列可编辑
            }
        };
        itemTable = new JTable(itemTableModel);
        itemTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        itemTable.setRowHeight(25);
        itemTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        JScrollPane itemScrollPane = new JScrollPane(itemTable);
        itemPanel.add(itemScrollPane, BorderLayout.CENTER);

        // 监听学分输入变化
        itemTableModel.addTableModelListener(e -> {
            if (e.getColumn() == 3) {
                calculateTotalAndGrade();
            }
        });

        // 统计面板
        JPanel statPanel = new JPanel(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        statPanel.add(new JLabel("认定总分:"), gbc);
        gbc.gridx = 1;
        totalScoreField = new JTextField(10);
        totalScoreField.setEditable(false);
        totalScoreField.setFont(new Font("微软雅黑", Font.BOLD, 14));
        totalScoreField.setHorizontalAlignment(JTextField.CENTER);
        statPanel.add(totalScoreField, gbc);

        gbc.gridx = 2;
        gbc.gridy = 0;
        statPanel.add(new JLabel("评定等级:"), gbc);
        gbc.gridx = 3;
        finalGradeField = new JTextField(10);
        finalGradeField.setEditable(false);
        finalGradeField.setFont(new Font("微软雅黑", Font.BOLD, 14));
        finalGradeField.setHorizontalAlignment(JTextField.CENTER);
        statPanel.add(finalGradeField, gbc);

        // 按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        submitButton = new JButton("提交审核");
        submitButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        submitButton.setPreferredSize(new Dimension(120, 38));
        submitButton.addActionListener(e -> doSubmit());

        resetButton = new JButton("重置");
        resetButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        resetButton.setPreferredSize(new Dimension(120, 38));
        resetButton.addActionListener(e -> resetAudit());

        JButton downloadButton = new JButton("下载材料");
        downloadButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        downloadButton.setPreferredSize(new Dimension(120, 38));
        downloadButton.addActionListener(e -> downloadMaterials());

        btnPanel.add(submitButton);
        btnPanel.add(resetButton);
        btnPanel.add(downloadButton);

        // 组装详细面板
        detailPanel.add(infoPanel, BorderLayout.NORTH);
        detailPanel.add(itemPanel, BorderLayout.CENTER);
        detailPanel.add(statPanel, BorderLayout.SOUTH);
        detailPanel.add(btnPanel, BorderLayout.SOUTH);

        // 使用分割面板
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listPanel, detailPanel);
        splitPane.setDividerLocation(550);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void loadAllApplications() {
        applicationTableModel.setRowCount(0);
        List<CreditApplication> applications = applicationService.getApplicationsByTeacher(teacher.getId());
        if (applications != null) {
            for (CreditApplication app : applications) {
                addApplicationToTable(app);
            }
        }
    }

    private void addApplicationToTable(CreditApplication app) {
        Student student = studentService.getStudentByUserId(app.getStudentId());
        String grade = student != null ? student.getGrade() : "";
        String college = student != null ? student.getCollege() : "";

        Object[] rowData = {
            app.getId(),
            app.getStudentNumber(),
            app.getStudentName(),
            grade,
            college,
            app.getApplyDate(),
            app.getTotalApplyScore(),
            getStatusText(app.getStatus())
        };
        applicationTableModel.addRow(rowData);
    }

    private String getStatusText(String status) {
        if ("PENDING".equals(status)) return "待审核";
        if ("APPROVED".equals(status)) return "已通过";
        if ("REJECTED".equals(status)) return "已驳回";
        return status;
    }

    private void doSearch() {
        String grade = gradeComboBox.getSelectedItem().toString();
        String college = collegeComboBox.getSelectedItem().toString();
        String name = nameField.getText().trim();
        String studentNumber = studentNumberField.getText().trim();

        applicationTableModel.setRowCount(0);
        List<CreditApplication> applications = applicationService.getApplicationsByTeacher(teacher.getId());

        if (applications != null) {
            for (CreditApplication app : applications) {
                Student student = studentService.getStudentByUserId(app.getStudentId());
                if (student == null) continue;

                // 过滤条件
                boolean match = true;

                if (!"全部".equals(grade) && !grade.equals(student.getGrade())) {
                    match = false;
                }
                if (!"全部".equals(college) && !college.equals(student.getCollege())) {
                    match = false;
                }
                if (!name.isEmpty() && (app.getStudentName() == null ||
                        !app.getStudentName().contains(name))) {
                    match = false;
                }
                if (!studentNumber.isEmpty() && (app.getStudentNumber() == null ||
                        !app.getStudentNumber().contains(studentNumber))) {
                    match = false;
                }

                if (match) {
                    addApplicationToTable(app);
                }
            }
        }
    }

    private void clearSearch() {
        gradeComboBox.setSelectedIndex(0);
        collegeComboBox.setSelectedIndex(0);
        nameField.setText("");
        studentNumberField.setText("");
        loadAllApplications();
    }

    private void selectApplication(CreditApplication app) {
        this.currentApplication = app;

        // 更新明细表格
        itemTableModel.setRowCount(0);
        if (app.getItems() != null) {
            for (CreditItem item : app.getItems()) {
                Object[] rowData = {
                    item.getCategory(),
                    item.getItemName(),
                    item.getApplyScore(),
                    item.getApprovedScore() != null ? item.getApprovedScore() : 0.0,
                    item.getMaterialPath() != null ? item.getMaterialPath() : "无"
                };
                itemTableModel.addRow(rowData);
            }
        }

        calculateTotalAndGrade();
    }

    private void calculateTotalAndGrade() {
        if (currentApplication == null) return;

        double total = 0.0;
        for (int i = 0; i < itemTableModel.getRowCount(); i++) {
            Object approvedObj = itemTableModel.getValueAt(i, 3);
            if (approvedObj != null) {
                try {
                    double approved = Double.parseDouble(approvedObj.toString());
                    total += approved;
                } catch (NumberFormatException ex) {
                    // ignore
                }
            }
        }

        totalScoreField.setText(String.valueOf(total));

        // 计算等级
        String grade = calculateGrade(total);
        finalGradeField.setText(grade);
    }

    private String calculateGrade(double totalScore) {
        // 单项4分及以上，或两项3分及以上或总分7分及以上 -> 优秀
        // 单项3分及以上或总分6分及以上 -> 良好
        // 总分5分及以上 -> 中等
        // 总分4分及以上 -> 及格
        // 总分4分以下 -> 不及格

        int count4Plus = 0;
        int count3Plus = 0;

        for (int i = 0; i < itemTableModel.getRowCount(); i++) {
            Object approvedObj = itemTableModel.getValueAt(i, 3);
            if (approvedObj != null) {
                try {
                    double approved = Double.parseDouble(approvedObj.toString());
                    if (approved >= 4) count4Plus++;
                    if (approved >= 3) count3Plus++;
                } catch (NumberFormatException ex) {
                    // ignore
                }
            }
        }

        if (count4Plus >= 1 || count3Plus >= 2 || totalScore >= 7) {
            return "优秀";
        }
        if (count3Plus >= 1 || totalScore >= 6) {
            return "良好";
        }
        if (totalScore >= 5) {
            return "中等";
        }
        if (totalScore >= 4) {
            return "及格";
        }
        return "不及格";
    }

    private void downloadMaterials() {
        if (currentApplication == null || currentApplication.getItems() == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个申请！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder paths = new StringBuilder("学生材料路径：\n\n");
        for (CreditItem item : currentApplication.getItems()) {
            if (item.getMaterialPath() != null && !item.getMaterialPath().isEmpty()) {
                paths.append("【").append(item.getItemName()).append("】\n");
                paths.append(item.getMaterialPath()).append("\n\n");
            }
        }

        if (paths.toString().equals("学生材料路径：\n\n")) {
            JOptionPane.showMessageDialog(this, "该申请没有上传材料！", "提示", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JTextArea textArea = new JTextArea(paths.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 300));
            JOptionPane.showMessageDialog(this, scrollPane, "材料路径", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void doSubmit() {
        if (currentApplication == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个申请！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要提交审核结果吗？\n审核通过后，学分将被正式认定。",
                "确认提交", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // 更新学分明细
        for (int i = 0; i < itemTableModel.getRowCount(); i++) {
            CreditItem item = currentApplication.getItems().get(i);
            Object approvedObj = itemTableModel.getValueAt(i, 3);
            if (approvedObj != null) {
                try {
                    double approved = Double.parseDouble(approvedObj.toString());
                    item.setApprovedScore(approved);
                } catch (NumberFormatException ex) {
                    item.setApprovedScore(0.0);
                }
            }
        }

        // 更新总分和等级
        double totalScore = 0.0;
        try {
            totalScore = Double.parseDouble(totalScoreField.getText());
        } catch (NumberFormatException ex) {
            totalScore = 0.0;
        }

        currentApplication.setTotalApprovedScore(totalScore);
        currentApplication.setGrade(finalGradeField.getText());
        currentApplication.setStatus("APPROVED");
        currentApplication.setApproveDate(DateUtil.formatDate(new Date()));
        currentApplication.setApproveOpinion("教师审核通过");

        boolean success = applicationService.approveApplication(currentApplication, currentApplication.getItems());

        if (success) {
            JOptionPane.showMessageDialog(this, "审核提交成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            loadAllApplications();
            resetAudit();
        } else {
            JOptionPane.showMessageDialog(this, "审核提交失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetAudit() {
        currentApplication = null;
        itemTableModel.setRowCount(0);
        totalScoreField.setText("");
        finalGradeField.setText("");
    }
}
