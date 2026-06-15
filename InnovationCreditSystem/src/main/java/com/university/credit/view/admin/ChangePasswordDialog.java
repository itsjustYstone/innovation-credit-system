package com.university.credit.view.admin;

import com.university.credit.model.User;
import com.university.credit.service.UserService;

import javax.swing.*;
import java.awt.*;

/**
 * 修改密码对话框
 */
public class ChangePasswordDialog extends JDialog {
    private JPasswordField oldPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private User currentUser;
    private UserService userService;

    public ChangePasswordDialog(JFrame parent, User user, UserService userService) {
        super(parent, "修改密码", true);
        this.currentUser = user;
        this.userService = userService;
        initComponents();
    }

    private void initComponents() {
        setSize(400, 280);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        setResizable(false);

        // 标题面板
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(0, 102, 204));
        titlePanel.setPreferredSize(new Dimension(0, 50));
        JLabel titleLabel = new JLabel("修改密码");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        oldPasswordField = new JPasswordField(20);
        newPasswordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("当前密码："), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(oldPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("新密码："), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(newPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("确认密码："), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(confirmPasswordField, gbc);

        JLabel tipLabel = new JLabel("密码长度至少6位");
        tipLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        tipLabel.setForeground(Color.GRAY);
        gbc.gridx = 1;
        gbc.gridy = 3;
        formPanel.add(tipLabel, gbc);

        add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton confirmBtn = new JButton("确定");
        confirmBtn.setPreferredSize(new Dimension(100, 32));
        confirmBtn.addActionListener(e -> doChangePassword());

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setPreferredSize(new Dimension(100, 32));
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void doChangePassword() {
        String oldPassword = new String(oldPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (oldPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入当前密码！", "提示", JOptionPane.WARNING_MESSAGE);
            oldPasswordField.requestFocus();
            return;
        }

        if (newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入新密码！", "提示", JOptionPane.WARNING_MESSAGE);
            newPasswordField.requestFocus();
            return;
        }

        if (newPassword.length() < 6) {
            JOptionPane.showMessageDialog(this, "新密码长度不能少于6位！", "提示", JOptionPane.WARNING_MESSAGE);
            newPasswordField.requestFocus();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的新密码不一致！", "提示", JOptionPane.WARNING_MESSAGE);
            confirmPasswordField.requestFocus();
            return;
        }

        boolean success = userService.changePassword(currentUser.getId(), oldPassword, newPassword);
        if (success) {
            JOptionPane.showMessageDialog(this, "密码修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "密码修改失败！\n当前密码可能不正确。", "错误", JOptionPane.ERROR_MESSAGE);
            oldPasswordField.setText("");
            oldPasswordField.requestFocus();
        }
    }
}