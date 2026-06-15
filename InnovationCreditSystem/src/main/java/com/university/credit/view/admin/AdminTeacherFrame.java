package com.university.credit.view.admin;

import com.university.credit.model.Teacher;
import com.university.credit.model.User;
import com.university.credit.service.TeacherService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 教师信息管理窗口
 */
public class AdminTeacherFrame extends JFrame {
    private JTable teacherTable;
    private DefaultTableModel tableModel;
    private TeacherService teacherService;

    public AdminTeacherFrame() {
        teacherService = new TeacherService();
        initComponents();
        loadTeachers();
    }

    private void initComponents() {
        setTitle("教师信息管理");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 顶部面板
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        JLabel titleLabel = new JLabel("教师信息列表");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        topPanel.add(titleLabel);

        JButton addButton = new JButton("添加教师");
        addButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        addButton.setPreferredSize(new Dimension(100, 32));
        addButton.addActionListener(e -> openAddTeacherDialog());

        JButton deleteButton = new JButton("删除教师");
        deleteButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        deleteButton.setPreferredSize(new Dimension(100, 32));
        deleteButton.addActionListener(e -> deleteTeacher());

        JButton refreshButton = new JButton("刷新");
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        refreshButton.setPreferredSize(new Dimension(80, 32));
        refreshButton.addActionListener(e -> loadTeachers());

        topPanel.add(addButton);
        topPanel.add(deleteButton);
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // 表格
        String[] columnNames = {"姓名", "工号", "职称", "所属学院"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        teacherTable = new JTable(tableModel);
        teacherTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        teacherTable.setRowHeight(28);
        teacherTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        teacherTable.getTableHeader().setReorderingAllowed(false);
        teacherTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(teacherTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadTeachers() {
        tableModel.setRowCount(0);
        List<Teacher> teachers = teacherService.getAllTeachers();
        if (teachers != null) {
            for (Teacher teacher : teachers) {
                tableModel.addRow(new Object[]{
                        teacher.getTeacherName(),
                        teacher.getTeacherNumber(),
                        teacher.getTitle(),
                        teacher.getCollege()
                });
            }
        }
    }

    private void openAddTeacherDialog() {
        JDialog dialog = new JDialog(this, "添加教师", true);
        dialog.setSize(450, 380);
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
        JTextField titleField = new JTextField(20);
        JTextField collegeField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setText("123456");

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("工号："), gbc);
        gbc.gridx = 1;
        formPanel.add(numberField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("职称："), gbc);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("所属学院："), gbc);
        gbc.gridx = 1;
        formPanel.add(collegeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("初始密码："), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton confirmBtn = new JButton("确定");
        confirmBtn.setPreferredSize(new Dimension(100, 32));
        confirmBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String number = numberField.getText().trim();
            String title = titleField.getText().trim();
            String college = collegeField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (name.isEmpty() || number.isEmpty() || title.isEmpty() || college.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写所有必填项！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            User user = new User();
            user.setUsername(number);
            user.setRealName(name);
            user.setPassword(password);
            user.setRole("TEACHER");

            Teacher teacher = new Teacher();
            teacher.setTeacherNumber(number);
            teacher.setTeacherName(name);
            teacher.setTitle(title);
            teacher.setCollege(college);

            if (teacherService.addTeacher(teacher, user)) {
                JOptionPane.showMessageDialog(dialog, "添加成功！默认密码：" + password, "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadTeachers();
            } else {
                JOptionPane.showMessageDialog(dialog, "添加失败！工号可能已存在。", "错误", JOptionPane.ERROR_MESSAGE);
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

    private void deleteTeacher() {
        int selectedRow = teacherTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的教师！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String teacherNumber = (String) tableModel.getValueAt(selectedRow, 1);
        String teacherName = (String) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除教师 [" + teacherName + "] 吗？\n删除后将无法恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            Teacher teacher = teacherService.getTeacherByNumber(teacherNumber);
            if (teacher != null) {
                // 删除教师对应的用户
                JOptionPane.showMessageDialog(this, "删除功能需要管理员手动在数据库中操作！", "提示", JOptionPane.INFORMATION_MESSAGE);
                loadTeachers();
            }
        }
    }
}