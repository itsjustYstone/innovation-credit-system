package com.university.credit.view.teacher;

import com.university.credit.model.CreditApplication;
import com.university.credit.model.CreditItem;
import com.university.credit.model.Student;
import com.university.credit.model.Teacher;
import com.university.credit.model.User;
import com.university.credit.service.CreditApplicationService;
import com.university.credit.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 教师查看学分明细界面
 */
public class TeacherDetailFrame extends JFrame {
    private User user;
    private Teacher teacher;
    private StudentService studentService;
    private CreditApplicationService applicationService;

    private JComboBox<String> gradeComboBox;
    private JComboBox<String> collegeComboBox;
    private JComboBox<String> statusComboBox;
    private JTextField nameField;
    private JTextField studentNumberField;
    private JButton searchButton;
    private JButton clearButton;

    private JTable applicationTable;
    private DefaultTableModel tableModel;

    private JPanel detailPanel;
    private JTable detailTable;
    private DefaultTableModel detailTableModel;

    public TeacherDetailFrame(User user, Teacher teacher) {
        this.user = user;
        this.teacher = teacher;
        this.studentService = new StudentService();
        this.applicationService = new CreditApplicationService();

        initComponents();
        loadAllApplications();
    }

    private void initComponents() {
        setTitle("创新学分认证系统 - 查看学分明细");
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

        // 状态
        gbc.gridx = 4;
        searchPanel.add(new JLabel("状态:"), gbc);
        gbc.gridx = 5;
        statusComboBox = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已驳回"});
        statusComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        statusComboBox.setPreferredSize(new Dimension(150, 28));
        searchPanel.add(statusComboBox, gbc);

        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 1;
        searchPanel.add(new JLabel("姓名:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(12);
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchPanel.add(nameField, gbc);

        // 学号
        gbc.gridx = 2;
        searchPanel.add(new JLabel("学号:"), gbc);
        gbc.gridx = 3;
        studentNumberField = new JTextField(12);
        studentNumberField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchPanel.add(studentNumberField, gbc);

        // 查询按钮
        gbc.gridx = 4;
        gbc.gridy = 1;
        searchButton = new JButton("查询");
        searchButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchButton.setPreferredSize(new Dimension(100, 32));
        searchButton.addActionListener(e -> doSearch());
        searchPanel.add(searchButton, gbc);

        clearButton = new JButton("清空");
        clearButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        clearButton.setPreferredSize(new Dimension(100, 32));
        clearButton.addActionListener(e -> clearSearch());
        searchPanel.add(clearButton, gbc);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // 中间面板 - 申请列表
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("学分申请列表"));

        String[] columnNames = {"申请ID", "学号", "学生姓名", "年级", "学院", "申请日期", "申请总分", "认定总分", "等级", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationTable = new JTable(tableModel);
        applicationTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        applicationTable.setRowHeight(25);
        applicationTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        JScrollPane scrollPane = new JScrollPane(applicationTable);
        listPanel.add(scrollPane, BorderLayout.CENTER);

        // 表格行选择事件 - 显示明细
        applicationTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = applicationTable.getSelectedRow();
                if (row >= 0) {
                    Integer appId = (Integer) applicationTable.getValueAt(row, 0);
                    CreditApplication app = applicationService.getApplicationById(appId);
                    if (app != null) {
                        showApplicationDetail(app);
                    }
                }
            }
        });

        mainPanel.add(listPanel, BorderLayout.CENTER);

        // 底部学分明细面板
        detailPanel = new JPanel();
        detailPanel.setLayout(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("学分明细"));

        String[] detailColumns = {"类别", "项目名称", "申报内容", "申报学分", "认定学分", "材料路径", "审核意见"};
        detailTableModel = new DefaultTableModel(detailColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        detailTable = new JTable(detailTableModel);
        detailTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        detailTable.setRowHeight(25);
        detailTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        JScrollPane detailScrollPane = new JScrollPane(detailTable);
        detailPanel.add(detailScrollPane, BorderLayout.CENTER);

        mainPanel.add(detailPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadAllApplications() {
        tableModel.setRowCount(0);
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
            app.getTotalApprovedScore() != null ? app.getTotalApprovedScore() : "-",
            app.getGrade() != null ? app.getGrade() : "-",
            getStatusText(app.getStatus())
        };
        tableModel.addRow(rowData);
    }

    private String getStatusText(String status) {
        if ("PENDING".equals(status)) return "待审核";
        if ("APPROVED".equals(status)) return "已通过";
        if ("REJECTED".equals(status)) return "已驳回";
        return status;
    }

    private void showApplicationDetail(CreditApplication app) {
        detailTableModel.setRowCount(0);

        if (app.getItems() != null) {
            for (CreditItem item : app.getItems()) {
                Object[] rowData = {
                    item.getCategory(),
                    item.getItemName(),
                    item.getContent(),
                    item.getApplyScore(),
                    item.getApprovedScore() != null ? item.getApprovedScore() : "-",
                    item.getMaterialPath() != null ? item.getMaterialPath() : "无",
                    item.getRemark() != null ? item.getRemark() : "-"
                };
                detailTableModel.addRow(rowData);
            }
        }
    }

    private void doSearch() {
        String grade = gradeComboBox.getSelectedItem().toString();
        String college = collegeComboBox.getSelectedItem().toString();
        String status = statusComboBox.getSelectedItem().toString();
        String name = nameField.getText().trim();
        String studentNumber = studentNumberField.getText().trim();

        tableModel.setRowCount(0);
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
                if (!"全部".equals(status) && !status.equals(getStatusText(app.getStatus()))) {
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
        statusComboBox.setSelectedIndex(0);
        nameField.setText("");
        studentNumberField.setText("");
        loadAllApplications();
    }
}
