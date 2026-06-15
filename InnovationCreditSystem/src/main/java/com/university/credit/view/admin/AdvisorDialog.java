package com.university.credit.view.admin;

import com.university.credit.model.Student;
import com.university.credit.model.Teacher;
import com.university.credit.service.StudentService;
import com.university.credit.service.TeacherService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * 导师分配对话框
 */
public class AdvisorDialog extends JDialog {
    private JComboBox<StudentItem> studentCombo;
    private JComboBox<TeacherItem> teacherCombo;
    private StudentService studentService;
    private TeacherService teacherService;

    public AdvisorDialog(JFrame parent) {
        super(parent, "导师分配", true);
        studentService = new StudentService();
        teacherService = new TeacherService();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setSize(500, 250);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 学生选择
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("选择学生："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        studentCombo = new JComboBox<>();
        studentCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        studentCombo.setPreferredSize(new Dimension(300, 30));
        formPanel.add(studentCombo, gbc);

        // 导师选择
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("分配导师："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        teacherCombo = new JComboBox<>();
        teacherCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        teacherCombo.setPreferredSize(new Dimension(300, 30));
        formPanel.add(teacherCombo, gbc);

        // 当前导师显示
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel currentAdvisorLabel = new JLabel("当前导师：未分配");
        currentAdvisorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        currentAdvisorLabel.setForeground(Color.GRAY);
        formPanel.add(currentAdvisorLabel, gbc);

        add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton confirmBtn = new JButton("确定分配");
        confirmBtn.setPreferredSize(new Dimension(120, 35));
        confirmBtn.addActionListener(e -> doAssign(currentAdvisorLabel));

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setPreferredSize(new Dimension(100, 35));
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // 学生选择变化时更新当前导师显示
        studentCombo.addActionListener(e -> updateCurrentAdvisor(currentAdvisorLabel));
    }

    private void loadData() {
        List<Student> students = studentService.getAllStudents();
        if (students != null) {
            for (Student student : students) {
                studentCombo.addItem(new StudentItem(student.getStudentName() + "（" + student.getStudentNumber() + "）",
                        student.getUserId(), student.getAdvisorName()));
            }
        }

        List<Teacher> teachers = teacherService.getAllTeachers();
        if (teachers != null) {
            for (Teacher teacher : teachers) {
                teacherCombo.addItem(new TeacherItem(teacher.getTeacherName() + " - " + teacher.getCollege(),
                        teacher.getUserId()));
            }
        }
    }

    private void updateCurrentAdvisor(JLabel label) {
        StudentItem selectedStudent = (StudentItem) studentCombo.getSelectedItem();
        if (selectedStudent != null) {
            String currentAdvisor = selectedStudent.getCurrentAdvisor();
            label.setText("当前导师：" + (currentAdvisor != null ? currentAdvisor : "未分配"));
        }
    }

    private void doAssign(JLabel currentAdvisorLabel) {
        StudentItem selectedStudent = (StudentItem) studentCombo.getSelectedItem();
        TeacherItem selectedTeacher = (TeacherItem) teacherCombo.getSelectedItem();

        if (selectedStudent == null) {
            JOptionPane.showMessageDialog(this, "请选择学生！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedTeacher == null) {
            JOptionPane.showMessageDialog(this, "请选择导师！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = studentService.assignAdvisor(selectedStudent.getUserId(), selectedTeacher.getUserId());
        if (success) {
            JOptionPane.showMessageDialog(this, "分配成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "分配失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class StudentItem {
        private final String displayText;
        private final Integer userId;
        private final String currentAdvisor;

        public StudentItem(String displayText, Integer userId, String currentAdvisor) {
            this.displayText = displayText;
            this.userId = userId;
            this.currentAdvisor = currentAdvisor;
        }

        public Integer getUserId() {
            return userId;
        }

        public String getCurrentAdvisor() {
            return currentAdvisor;
        }

        @Override
        public String toString() {
            return displayText;
        }
    }

    private static class TeacherItem {
        private final String displayText;
        private final Integer userId;

        public TeacherItem(String displayText, Integer userId) {
            this.displayText = displayText;
            this.userId = userId;
        }

        public Integer getUserId() {
            return userId;
        }

        @Override
        public String toString() {
            return displayText;
        }
    }
}