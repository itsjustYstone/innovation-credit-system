package com.university.credit.view.student;

import com.university.credit.model.CreditApplication;
import com.university.credit.model.Student;
import com.university.credit.model.User;
import com.university.credit.service.CreditApplicationService;
import com.university.credit.service.StudentService;
import com.university.credit.service.UserService;
import com.university.credit.view.LoginFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 学生主界面
 */
public class StudentMainFrame extends JFrame {
    private User currentUser;
    private Student currentStudent;
    private StudentService studentService;
    private CreditApplicationService applicationService;
    private UserService userService;

    private JLabel nameLabel;
    private JLabel studentNumberLabel;
    private JLabel majorLabel;
    private JLabel advisorLabel;

    public StudentMainFrame(User user) {
        this.currentUser = user;
        this.studentService = new StudentService();
        this.applicationService = new CreditApplicationService();
        this.userService = new UserService();
        this.currentStudent = studentService.getStudentByUserId(user.getId());

        initComponents();
        loadStudentInfo();
    }

    private void initComponents() {
        setTitle("创新学分认证系统 - 学生端");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();

        JMenu standardsMenu = new JMenu("查看认证标准");
        JMenuItem viewStandardsItem = new JMenuItem("查看认证标准");
        viewStandardsItem.addActionListener(e -> openStandardsFrame());
        standardsMenu.add(viewStandardsItem);

        JMenu applyMenu = new JMenu("申请学分");
        JMenuItem applyItem = new JMenuItem("申请学分");
        applyItem.addActionListener(e -> openApplyFrame());
        applyMenu.add(applyItem);

        JMenu recordMenu = new JMenu("查看申请记录");
        JMenuItem viewRecordsItem = new JMenuItem("查看申请记录");
        viewRecordsItem.addActionListener(e -> showApplicationRecords());
        recordMenu.add(viewRecordsItem);

        JMenu passwordMenu = new JMenu("修改密码");
        JMenuItem changePasswordItem = new JMenuItem("修改密码");
        changePasswordItem.addActionListener(e -> showChangePasswordDialog());
        passwordMenu.add(changePasswordItem);

        JMenu logoutMenu = new JMenu("退出登录");
        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.addActionListener(e -> doLogout());
        logoutMenu.add(logoutItem);

        menuBar.add(standardsMenu);
        menuBar.add(applyMenu);
        menuBar.add(recordMenu);
        menuBar.add(passwordMenu);
        menuBar.add(logoutMenu);

        setJMenuBar(menuBar);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 学生信息面板
        JPanel infoPanel = createInfoPanel();
        mainPanel.add(infoPanel, BorderLayout.NORTH);

        // 欢迎面板
        JPanel welcomePanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("欢迎使用创新学分认证系统", JLabel.CENTER);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        welcomeLabel.setForeground(new Color(0, 102, 204));
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);

        JLabel tipLabel = new JLabel("请选择上方菜单进行操作", JLabel.CENTER);
        tipLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        tipLabel.setForeground(Color.GRAY);
        welcomePanel.add(tipLabel, BorderLayout.SOUTH);

        mainPanel.add(welcomePanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204), 2),
                "学生信息",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 14),
                new Color(0, 102, 204)
        ));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("姓名:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        nameLabel = new JLabel();
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(nameLabel, gbc);

        // 学号
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        panel.add(new JLabel("学号:"), gbc);

        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        studentNumberLabel = new JLabel();
        studentNumberLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(studentNumberLabel, gbc);

        // 专业
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("专业:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        majorLabel = new JLabel();
        majorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(majorLabel, gbc);

        // 指导教师
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("指导教师:"), gbc);

        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        advisorLabel = new JLabel();
        advisorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(advisorLabel, gbc);

        return panel;
    }

    private void loadStudentInfo() {
        if (currentStudent != null) {
            nameLabel.setText(currentStudent.getStudentName() != null ? currentStudent.getStudentName() : currentUser.getRealName());
            studentNumberLabel.setText(currentStudent.getStudentNumber() != null ? currentStudent.getStudentNumber() : "");
            majorLabel.setText(currentStudent.getMajor() != null ? currentStudent.getMajor() : "");
            advisorLabel.setText(currentStudent.getAdvisorName() != null ? currentStudent.getAdvisorName() : "未分配");
        } else {
            nameLabel.setText(currentUser.getRealName());
            studentNumberLabel.setText("");
            majorLabel.setText("");
            advisorLabel.setText("未分配");
        }
    }

    private void openStandardsFrame() {
        new StudentStandardsFrame().setVisible(true);
    }

    private void openApplyFrame() {
        if (currentStudent == null) {
            JOptionPane.showMessageDialog(this, "无法获取学生信息，请联系管理员！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        new StudentApplyFrame(currentStudent, currentUser).setVisible(true);
    }

    private void showApplicationRecords() {
        if (currentStudent == null) {
            JOptionPane.showMessageDialog(this, "无法获取学生信息，请联系管理员！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "我的申请记录", true);
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 创建表格模型
        String[] columnNames = {"申请编号", "申请日期", "指导教师", "申请总分", "认定总分", "等级", "状态"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(240, 240, 240));

        // 加载数据
        List<CreditApplication> applications = applicationService.getApplicationsByStudent(currentStudent.getId());
        for (CreditApplication app : applications) {
            Object[] rowData = {
                app.getApplicationNumber(),
                app.getApplyDate(),
                app.getTeacherName() != null ? app.getTeacherName() : "",
                app.getTotalApplyScore(),
                app.getTotalApprovedScore() != null ? app.getTotalApprovedScore() : "",
                app.getGrade() != null ? app.getGrade() : "",
                getStatusText(app.getStatus())
            };
            tableModel.addRow(rowData);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 底部按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeButton = new JButton("关闭");
        closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        closeButton.setPreferredSize(new Dimension(100, 30));
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private String getStatusText(String status) {
        if (status == null) return "";
        switch (status) {
            case "PENDING": return "待审核";
            case "APPROVED": return "已通过";
            case "REJECTED": return "已驳回";
            default: return status;
        }
    }

    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(this, "修改密码", true);
        dialog.setSize(400, 220);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPasswordField oldPasswordField = new JPasswordField(20);
        JPasswordField newPasswordField = new JPasswordField(20);
        JPasswordField confirmPasswordField = new JPasswordField(20);

        // 原密码
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("原密码:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        panel.add(oldPasswordField, gbc);

        // 新密码
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("新密码:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        panel.add(newPasswordField, gbc);

        // 确认新密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("确认新密码:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        panel.add(confirmPasswordField, gbc);

        // 按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton confirmButton = new JButton("确认");
        confirmButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        confirmButton.setPreferredSize(new Dimension(90, 30));
        confirmButton.addActionListener(e -> {
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (oldPassword.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入原密码！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (newPassword.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入新密码！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog, "两次输入的新密码不一致！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (newPassword.length() < 6) {
                JOptionPane.showMessageDialog(dialog, "新密码长度不能少于6位！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean success = userService.changePassword(currentUser.getId(), oldPassword, newPassword);
            if (success) {
                JOptionPane.showMessageDialog(dialog, "密码修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "原密码错误！", "失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        cancelButton.setPreferredSize(new Dimension(90, 30));
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void doLogout() {
        int choice = JOptionPane.showConfirmDialog(this, "确定要退出登录吗？", "确认",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}