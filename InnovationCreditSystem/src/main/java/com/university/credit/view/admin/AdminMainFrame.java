package com.university.credit.view.admin;

import com.university.credit.model.User;
import com.university.credit.service.UserService;
import com.university.credit.view.LoginFrame;

import javax.swing.*;
import java.awt.*;

/**
 * 管理员主窗口
 */
public class AdminMainFrame extends JFrame {
    private User currentUser;
    private UserService userService;

    public AdminMainFrame(User user) {
        this.currentUser = user;
        this.userService = new UserService();
        initComponents();
    }

    private void initComponents() {
        setTitle("创新学分认证系统 - 管理员");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 顶部信息面板
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setPreferredSize(new Dimension(0, 80));
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 25));

        JLabel titleLabel = new JLabel("创新学分认证系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        JLabel welcomeLabel = new JLabel("欢迎，" + currentUser.getRealName() + "（管理员）");
        welcomeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel);

        add(headerPanel, BorderLayout.NORTH);

        // 主内容区域
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 功能按钮区
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(3, 2, 15, 15));

        JButton teacherBtn = createMenuButton("教师信息管理", "管理教师基本信息");
        teacherBtn.addActionListener(e -> openTeacherFrame());

        JButton studentBtn = createMenuButton("学生信息管理", "管理学生基本信息");
        studentBtn.addActionListener(e -> openStudentFrame());

        JButton advisorBtn = createMenuButton("导师分配", "为学生分配指导教师");
        advisorBtn.addActionListener(e -> openAdvisorDialog());

        JButton statsBtn = createMenuButton("学分统计", "查看学分申请统计");
        statsBtn.addActionListener(e -> openStatisticsFrame());

        JButton passwordBtn = createMenuButton("修改密码", "修改当前账户密码");
        passwordBtn.addActionListener(e -> openChangePasswordDialog());

        JButton logoutBtn = createMenuButton("退出登录", "退出系统并返回登录界面");
        logoutBtn.addActionListener(e -> doLogout());

        buttonPanel.add(teacherBtn);
        buttonPanel.add(studentBtn);
        buttonPanel.add(advisorBtn);
        buttonPanel.add(statsBtn);
        buttonPanel.add(passwordBtn);
        buttonPanel.add(logoutBtn);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // 底部状态栏
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 5));
        statusPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        JLabel statusLabel = new JLabel("当前用户：" + currentUser.getUsername() + " | 角色：管理员");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        statusLabel.setForeground(Color.GRAY);
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);
    }

    private JButton createMenuButton(String title, String description) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout(10, 5));
        button.setPreferredSize(new Dimension(200, 80));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        button.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setForeground(new Color(51, 51, 51));

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        descLabel.setForeground(Color.GRAY);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(titleLabel);
        textPanel.add(descLabel);

        button.add(textPanel, BorderLayout.CENTER);
        return button;
    }

    private void openTeacherFrame() {
        AdminTeacherFrame frame = new AdminTeacherFrame();
        frame.setVisible(true);
    }

    private void openStudentFrame() {
        AdminStudentFrame frame = new AdminStudentFrame();
        frame.setVisible(true);
    }

    private void openAdvisorDialog() {
        AdvisorDialog dialog = new AdvisorDialog(this);
        dialog.setVisible(true);
    }

    private void openStatisticsFrame() {
        AdminStatisticsFrame frame = new AdminStatisticsFrame();
        frame.setVisible(true);
    }

    private void openChangePasswordDialog() {
        ChangePasswordDialog dialog = new ChangePasswordDialog(this, currentUser, userService);
        dialog.setVisible(true);
    }

    private void doLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要退出登录吗？", "确认退出",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> {
            User adminUser = new User("admin", "系统管理员", "ADMIN");
            adminUser.setId(1);
            new AdminMainFrame(adminUser).setVisible(true);
        });
    }
}