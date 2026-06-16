package com.university.credit.view.admin;

import com.university.credit.model.Student;
import com.university.credit.model.User;
import com.university.credit.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 学生信息管理窗口
 */
public class AdminStudentFrame extends JFrame {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private StudentService studentService;

    public AdminStudentFrame() {
        studentService = new StudentService();
        initComponents();
        loadStudents();
    }

    private void initComponents() {
        setTitle("学生信息管理");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 顶部面板
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        JLabel titleLabel = new JLabel("学生信息列表");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        topPanel.add(titleLabel);

        JButton addButton = new JButton("添加学生");
        addButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        addButton.setPreferredSize(new Dimension(100, 32));
        addButton.addActionListener(e -> openAddStudentDialog());

        JButton assignButton = new JButton("分配导师");
        assignButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        assignButton.setPreferredSize(new Dimension(100, 32));
        assignButton.addActionListener(e -> openAssignAdvisorDialog());

        JButton refreshButton = new JButton("刷新");
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        refreshButton.setPreferredSize(new Dimension(80, 32));
        refreshButton.addActionListener(e -> loadStudents());

        topPanel.add(addButton);
        topPanel.add(assignButton);
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // 表格
        String[] columnNames = {"姓名", "学号", "年级", "专业", "学院", "导师"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        studentTable.setRowHeight(28);
        studentTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        studentTable.getTableHeader().setReorderingAllowed(false);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadStudents() {
        tableModel.setRowCount(0);
        List<Student> students = studentService.getAllStudents();
        if (students != null) {
            for (Student student : students) {
                tableModel.addRow(new Object[]{
                        student.getStudentName(),
                        student.getStudentNumber(),
                        student.getGrade(),
                        student.getMajor(),
                        student.getCollege(),
                        student.getAdvisorName() != null ? student.getAdvisorName() : "未分配"
                });
            }
        }
    }

    private void openAddStudentDialog() {
        JDialog dialog = new JDialog(this, "添加学生", true);
        dialog.setSize(480, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextField numberField = new JTextField(20);
        JTextField gradeField = new JTextField(20);
        JTextField majorField = new JTextField(20);
        JTextField collegeField = new JTextField(20);
        JTextField classField = new JTextField(20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("学号："), gbc);
        gbc.gridx = 1;
        formPanel.add(numberField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("年级："), gbc);
        gbc.gridx = 1;
        formPanel.add(gradeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("专业："), gbc);
        gbc.gridx = 1;
        formPanel.add(majorField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("学院："), gbc);
        gbc.gridx = 1;
        formPanel.add(collegeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("班级："), gbc);
        gbc.gridx = 1;
        formPanel.add(classField, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton confirmBtn = new JButton("确定");
        confirmBtn.setPreferredSize(new Dimension(100, 32));
        confirmBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String number = numberField.getText().trim();
            String grade = gradeField.getText().trim();
            String major = majorField.getText().trim();
            String college = collegeField.getText().trim();
            String className = classField.getText().trim();

            if (name.isEmpty() || number.isEmpty() || grade.isEmpty() || major.isEmpty() || college.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写所有必填项！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            User user = new User();
            user.setUsername(number);
            user.setRealName(name);
            user.setRole("STUDENT");

            Student student = new Student();
            student.setStudentNumber(number);
            student.setStudentName(name);
            student.setGrade(grade);
            student.setMajor(major);
            student.setCollege(college);
            student.setClassName(className);

            if (studentService.addStudent(student, user)) {
                JOptionPane.showMessageDialog(dialog, "添加成功！默认密码：123456", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadStudents();
            } else {
                JOptionPane.showMessageDialog(dialog, "添加失败！学号可能已存在。", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setPreferredSize(new Dimension(100, 32));
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void openAssignAdvisorDialog() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要分配导师的学生！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String studentNumber = (String) tableModel.getValueAt(selectedRow, 1);
        String studentName = (String) tableModel.getValueAt(selectedRow, 0);

        JDialog dialog = new JDialog(this, "分配导师", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        formPanel.add(new JLabel("学生：" + studentName + "（" + studentNumber + "）"), gbc);

        gbc.gridy = 1;
        formPanel.add(new JLabel("选择导师："), gbc);

        gbc.gridy = 2;
        gbc.weightx = 1.0;
        JComboBox<TeacherItem> teacherCombo = new JComboBox<>();
        teacherCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));

        List<Student> students = studentService.getAllStudents();
        Student currentStudent = null;
        if (students != null) {
            for (Student s : students) {
                if (s.getStudentNumber().equals(studentNumber)) {
                    currentStudent = s;
                    break;
                }
            }
        }

        final Student studentToAssign = currentStudent;

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton confirmBtn = new JButton("确定");
        confirmBtn.setPreferredSize(new Dimension(100, 32));
        confirmBtn.addActionListener(e -> {
            TeacherItem selectedTeacher = (TeacherItem) teacherCombo.getSelectedItem();
            if (selectedTeacher == null) {
                JOptionPane.showMessageDialog(dialog, "请选择导师！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (studentToAssign != null) {
                boolean success = studentService.assignAdvisor(studentToAssign.getUserId(), selectedTeacher.getUserId());
                if (success) {
                    JOptionPane.showMessageDialog(dialog, "分配成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadStudents();
                } else {
                    JOptionPane.showMessageDialog(dialog, "分配失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setPreferredSize(new Dimension(100, 32));
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private static class TeacherItem {
        private final String name;
        private final Integer userId;

        public TeacherItem(String name, Integer userId) {
            this.name = name;
            this.userId = userId;
        }

        public Integer getUserId() {
            return userId;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}