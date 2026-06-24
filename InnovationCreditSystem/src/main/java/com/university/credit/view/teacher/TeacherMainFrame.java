package com.university.credit.view.teacher;

import com.university.credit.model.CreditApplication;
import com.university.credit.model.Teacher;
import com.university.credit.model.User;
import com.university.credit.service.CreditApplicationService;
import com.university.credit.service.TeacherService;
import com.university.credit.service.UserService;
import com.university.credit.view.LoginFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * 教师主界面
 */
public class TeacherMainFrame extends JFrame {
    private User user;
    private Teacher teacher;
    private TeacherService teacherService;
    private CreditApplicationService applicationService;
    private UserService userService;

    private JLabel nameLabel;
    private JLabel titleLabel;
    private JLabel collegeLabel;
    private JTable pendingTable;
    private DefaultTableModel tableModel;

    public TeacherMainFrame(User user) {
        this.user = user;
        this.teacherService = new TeacherService();
        this.applicationService = new CreditApplicationService();
        this.userService = new UserService();
        this.teacher = teacherService.getTeacherByUserId(user.getId());

        initComponents();
        loadPendingApplications();
    }

    private void initComponents() {
        setTitle("创新学分认证系统 - 教师端");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();

        JMenu pendingMenu = new JMenu("待审核申请");
        pendingMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        JMenuItem viewPendingItem = new JMenuItem("查看待审核申请");
        viewPendingItem.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        viewPendingItem.addActionListener(e -> loadPendingApplications());
        pendingMenu.add(viewPendingItem);
        menuBar.add(pendingMenu);

        JMenu auditMenu = new JMenu("审核学分");
        auditMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        JMenuItem auditItem = new JMenuItem("审核学分申请");
        auditItem.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        auditItem.addActionListener(e -> openAuditFrame());
        auditMenu.add(auditItem);
        menuBar.add(auditMenu);

        JMenu detailMenu = new JMenu("查看学分明细");
        detailMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        JMenuItem detailItem = new JMenuItem("学分明细查看");
        detailItem.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        detailItem.addActionListener(e -> openDetailFrame());
        detailMenu.add(detailItem);
        menuBar.add(detailMenu);

        JMenu passwordMenu = new JMenu("修改密码");
        passwordMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        JMenuItem changePwdItem = new JMenuItem("修改密码");
        changePwdItem.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        changePwdItem.addActionListener(e -> showChangePasswordDialog());
        passwordMenu.add(changePwdItem);
        menuBar.add(passwordMenu);

        JMenu logoutMenu = new JMenu("退出登录");
        logoutMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        logoutItem.addActionListener(e -> doLogout());
        logoutMenu.add(logoutItem);
        menuBar.add(logoutMenu);

        setJMenuBar(menuBar);

        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // 顶部教师信息面板
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("教师信息"));
        infoPanel.setPreferredSize(new Dimension(0, 100));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        infoPanel.add(new JLabel("姓名:"), gbc);

        gbc.gridx = 1;
        nameLabel = new JLabel(user.getRealName() != null ? user.getRealName() : "");
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        infoPanel.add(nameLabel, gbc);

        gbc.gridx = 2;
        infoPanel.add(new JLabel("职称:"), gbc);

        gbc.gridx = 3;
        titleLabel = new JLabel(teacher != null && teacher.getTitle() != null ? teacher.getTitle() : "");
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        infoPanel.add(titleLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        infoPanel.add(new JLabel("学院:"), gbc);

        gbc.gridx = 1;
        collegeLabel = new JLabel(teacher != null && teacher.getCollege() != null ? teacher.getCollege() : "");
        collegeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        infoPanel.add(collegeLabel, gbc);

        gbc.gridx = 2;
        infoPanel.add(new JLabel("工号:"), gbc);

        gbc.gridx = 3;
        JLabel numberLabel = new JLabel(teacher != null && teacher.getTeacherNumber() != null ? teacher.getTeacherNumber() : user.getUsername());
        numberLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        infoPanel.add(numberLabel, gbc);

        mainPanel.add(infoPanel, BorderLayout.NORTH);

        // 待审核申请表格
        JPanel tablePanel = new JPanel();
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("待审核申请"));

        String[] columnNames = {"申请编号", "学生姓名", "学号", "申请日期", "申请总分", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        pendingTable = new JTable(tableModel);
        pendingTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        pendingTable.setRowHeight(25);
        pendingTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        JScrollPane scrollPane = new JScrollPane(pendingTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // 表格双击查看详情
        pendingTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = pendingTable.getSelectedRow();
                    if (row >= 0) {
                        Integer appId = (Integer) pendingTable.getValueAt(row, 0);
                        showApplicationDetail(appId);
                    }
                }
            }
        });

        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton refreshButton = new JButton("刷新列表");
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        refreshButton.setPreferredSize(new Dimension(120, 35));
        refreshButton.addActionListener(e -> loadPendingApplications());
        buttonPanel.add(refreshButton);

        JButton auditButton = new JButton("审核");
        auditButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        auditButton.setPreferredSize(new Dimension(120, 35));
        auditButton.addActionListener(e -> {
            int row = pendingTable.getSelectedRow();
            if (row >= 0) {
                Integer appId = (Integer) pendingTable.getValueAt(row, 0);
                openAuditForApplication(appId);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择要审核的申请！", "提示", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonPanel.add(auditButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadPendingApplications() {
        tableModel.setRowCount(0);
        if (teacher != null) {
            List<CreditApplication> applications = applicationService.getPendingApplicationsByTeacher(teacher.getId());
            if (applications != null) {
                for (CreditApplication app : applications) {
                    Object[] rowData = {
                        app.getId(),
                        app.getStudentName(),
                        app.getStudentNumber(),
                        app.getApplyDate(),
                        app.getTotalApplyScore(),
                        "待审核"
                    };
                    tableModel.addRow(rowData);
                }
            }
        }
    }

    private void openAuditFrame() {
        if (teacher != null) {
            TeacherAuditFrame auditFrame = new TeacherAuditFrame(user, teacher);
            auditFrame.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "无法获取教师信息！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAuditForApplication(Integer appId) {
        if (teacher != null) {
            TeacherAuditFrame auditFrame = new TeacherAuditFrame(user, teacher, appId);
            auditFrame.setVisible(true);
            loadPendingApplications();
        }
    }

    private void openDetailFrame() {
        if (teacher != null) {
            TeacherDetailFrame detailFrame = new TeacherDetailFrame(user, teacher);
            detailFrame.setVisible(true);
        }
    }

    private void showApplicationDetail(Integer appId) {
        CreditApplication app = applicationService.getApplicationById(appId);
        if (app != null) {
            String detail = "申请编号: " + app.getApplicationNumber() + "\n" +
                    "学生姓名: " + app.getStudentName() + "\n" +
                    "学号: " + app.getStudentNumber() + "\n" +
                    "申请日期: " + app.getApplyDate() + "\n" +
                    "申请总分: " + app.getTotalApplyScore() + "\n" +
                    "认定总分: " + (app.getTotalApprovedScore() != null ? app.getTotalApprovedScore() : "未认定") + "\n" +
                    "等级: " + (app.getGrade() != null ? app.getGrade() : "未评定") + "\n" +
                    "状态: " + app.getStatus();
            JOptionPane.showMessageDialog(this, detail, "申请详情", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(this, "修改密码", true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPasswordField oldPwdField = new JPasswordField(20);
        JPasswordField newPwdField = new JPasswordField(20);
        JPasswordField confirmPwdField = new JPasswordField(20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("原密码:"), gbc);
        gbc.gridx = 1;
        formPanel.add(oldPwdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("新密码:"), gbc);
        gbc.gridx = 1;
        formPanel.add(newPwdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("确认密码:"), gbc);
        gbc.gridx = 1;
        formPanel.add(confirmPwdField, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton okBtn = new JButton("确定");
        okBtn.setPreferredSize(new Dimension(100, 30));
        okBtn.addActionListener(e -> {
            String oldPwd = new String(oldPwdField.getPassword());
            String newPwd = new String(newPwdField.getPassword());
            String confirmPwd = new String(confirmPwdField.getPassword());

            if (oldPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写所有密码字段！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!newPwd.equals(confirmPwd)) {
                JOptionPane.showMessageDialog(dialog, "新密码与确认密码不一致！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (newPwd.length() < 6) {
                JOptionPane.showMessageDialog(dialog, "新密码长度不能少于6位！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean success = userService.changePassword(user.getId(), oldPwd, newPwd);
            if (success) {
                JOptionPane.showMessageDialog(dialog, "密码修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "原密码错误！", "失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setPreferredSize(new Dimension(100, 30));
        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(okBtn);
        btnPanel.add(cancelBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setResizable(false);
        dialog.setVisible(true);
    }

    private void doLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要退出登录吗？", "确认退出",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}
