package com.university.credit.view.student;

import com.university.credit.model.CreditApplication;
import com.university.credit.model.CreditItem;
import com.university.credit.model.CreditStandard;
import com.university.credit.model.Student;
import com.university.credit.model.Teacher;
import com.university.credit.model.User;
import com.university.credit.service.CreditApplicationService;
import com.university.credit.service.CreditStandardService;
import com.university.credit.service.TeacherService;
import com.university.credit.util.DateUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;

/**
 * 学生申请学分界面
 */
public class StudentApplyFrame extends JFrame {
    private Student currentStudent;
    private User currentUser;
    private TeacherService teacherService;
    private CreditStandardService standardService;
    private CreditApplicationService applicationService;

    private JComboBox<TeacherItem> teacherComboBox;
    private JTable itemsTable;
    private DefaultTableModel itemsTableModel;
    private JTextField totalScoreField;
    private JButton addItemButton;
    private JButton removeItemButton;
    private JButton submitButton;
    private JButton cancelButton;

    private List<CreditItem> creditItems;

    public StudentApplyFrame(Student student, User user) {
        this.currentStudent = student;
        this.currentUser = user;
        this.teacherService = new TeacherService();
        this.standardService = new CreditStandardService();
        this.applicationService = new CreditApplicationService();
        this.creditItems = new ArrayList<>();

        initComponents();
        loadTeachers();
    }

    private void initComponents() {
        setTitle("申请学分");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 顶部标题
        JLabel titleLabel = new JLabel("创新学分申请", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(new Color(0, 102, 204));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 中间面板 - 表单和学分项
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        // 基本信息面板
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204)),
                "基本信息",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 14),
                new Color(0, 102, 204)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 学生姓名
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        infoPanel.add(new JLabel("学生姓名:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        JTextField studentNameField = new JTextField(20);
        studentNameField.setText(currentStudent.getStudentName() != null ? currentStudent.getStudentName() : currentUser.getRealName());
        studentNameField.setEditable(false);
        studentNameField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        infoPanel.add(studentNameField, gbc);

        // 学号
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        infoPanel.add(new JLabel("学号:"), gbc);

        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        JTextField studentNumberField = new JTextField(20);
        studentNumberField.setText(currentStudent.getStudentNumber() != null ? currentStudent.getStudentNumber() : "");
        studentNumberField.setEditable(false);
        studentNumberField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        infoPanel.add(studentNumberField, gbc);

        // 专业
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        infoPanel.add(new JLabel("专业:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        JTextField majorField = new JTextField(20);
        majorField.setText(currentStudent.getMajor() != null ? currentStudent.getMajor() : "");
        majorField.setEditable(false);
        majorField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        infoPanel.add(majorField, gbc);

        // 指导教师
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0;
        infoPanel.add(new JLabel("指导教师:"), gbc);

        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        teacherComboBox = new JComboBox<>();
        teacherComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        infoPanel.add(teacherComboBox, gbc);

        centerPanel.add(infoPanel, BorderLayout.NORTH);

        // 学分项表格
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204)),
                "学分申请明细",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 14),
                new Color(0, 102, 204)
        ));

        // 创建表格模型
        String[] columnNames = {"类别", "项目名称", "内容描述", "申请学分", "材料路径"};
        itemsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemsTable = new JTable(itemsTableModel);
        itemsTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        itemsTable.setRowHeight(28);
        itemsTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        itemsTable.getTableHeader().setBackground(new Color(240, 240, 240));

        // 设置列宽
        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        itemsTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        itemsTable.getColumnModel().getColumn(2).setPreferredWidth(250);
        itemsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        itemsTable.getColumnModel().getColumn(4).setPreferredWidth(200);

        // 单元格居中
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        itemsTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(itemsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // 表格按钮面板
        JPanel tableButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        addItemButton = new JButton("添加学分项");
        addItemButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        addItemButton.setPreferredSize(new Dimension(110, 30));
        addItemButton.addActionListener(e -> showAddItemDialog());
        tableButtonPanel.add(addItemButton);

        removeItemButton = new JButton("删除选中项");
        removeItemButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        removeItemButton.setPreferredSize(new Dimension(110, 30));
        removeItemButton.addActionListener(e -> removeSelectedItem());
        tableButtonPanel.add(removeItemButton);

        // 总分显示
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(new JLabel("申请总分:"));
        totalScoreField = new JTextField(8);
        totalScoreField.setText("0.0");
        totalScoreField.setEditable(false);
        totalScoreField.setFont(new Font("微软雅黑", Font.BOLD, 14));
        totalScoreField.setHorizontalAlignment(JTextField.CENTER);
        totalScoreField.setBackground(new Color(245, 245, 245));
        totalPanel.add(totalScoreField);

        tableButtonPanel.add(Box.createHorizontalStrut(50));
        tableButtonPanel.add(totalPanel);

        tablePanel.add(tableButtonPanel, BorderLayout.SOUTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));

        submitButton = new JButton("提交申请");
        submitButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        submitButton.setPreferredSize(new Dimension(120, 38));
        submitButton.setBackground(new Color(0, 153, 76));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.addActionListener(e -> submitApplication());

        cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        cancelButton.setPreferredSize(new Dimension(120, 38));
        cancelButton.addActionListener(e -> dispose());

        bottomPanel.add(submitButton);
        bottomPanel.add(cancelButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadTeachers() {
        List<Teacher> teachers = teacherService.getAllTeachers();
        teacherComboBox.addItem(new TeacherItem(null, "请选择指导教师"));
        for (Teacher teacher : teachers) {
            teacherComboBox.addItem(new TeacherItem(teacher, teacher.getTeacherName()));
        }

        // 如果学生已有指导教师，选中它
        if (currentStudent.getAdvisorId() != null) {
            for (int i = 1; i < teacherComboBox.getItemCount(); i++) {
                TeacherItem item = teacherComboBox.getItemAt(i);
                if (item.teacher.getId().equals(currentStudent.getId())) {
                    teacherComboBox.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void showAddItemDialog() {
        JDialog dialog = new JDialog(this, "添加学分项", true);
        dialog.setSize(550, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainDialogPanel = new JPanel(new BorderLayout(10, 10));
        mainDialogPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // 表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "学分项信息",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 13)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 类别
        JComboBox<String> categoryComboBox = new JComboBox<>();
        categoryComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        List<String> categories = standardService.getAllCategories();
        categoryComboBox.addItem("请选择类别");
        for (String category : categories) {
            categoryComboBox.addItem(category);
        }

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("类别:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        formPanel.add(categoryComboBox, gbc);

        // 项目名称
        JComboBox<String> itemNameComboBox = new JComboBox<>();
        itemNameComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        itemNameComboBox.addItem("请先选择类别");

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("项目名称:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        formPanel.add(itemNameComboBox, gbc);

        // 类别选择时更新项目名称
        categoryComboBox.addActionListener(e -> {
            String selectedCategory = (String) categoryComboBox.getSelectedItem();
            itemNameComboBox.removeAllItems();
            if (selectedCategory != null && !selectedCategory.equals("请选择类别")) {
                List<CreditStandard> standards = standardService.getStandardsByCategory(selectedCategory);
                itemNameComboBox.addItem("请选择项目");
                for (CreditStandard standard : standards) {
                    itemNameComboBox.addItem(standard.getItemName());
                }
            } else {
                itemNameComboBox.addItem("请先选择类别");
            }
        });

        // 内容描述
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("内容描述:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        JTextArea contentArea = new JTextArea(4, 20);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        formPanel.add(contentScrollPane, gbc);

        // 申请学分
        JTextField applyScoreField = new JTextField(20);
        applyScoreField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        applyScoreField.setHorizontalAlignment(JTextField.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        formPanel.add(new JLabel("申请学分:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        formPanel.add(applyScoreField, gbc);

        // 材料路径
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        formPanel.add(new JLabel("材料路径:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        JTextField materialPathField = new JTextField(20);
        materialPathField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        formPanel.add(materialPathField, gbc);

        // 提示信息
        JLabel tipLabel = new JLabel("提示：项目名称从认证标准中选择，学分将根据标准自动匹配");
        tipLabel.setFont(new Font("微软雅黑", Font.ITALIC, 11));
        tipLabel.setForeground(Color.GRAY);

        mainDialogPanel.add(formPanel, BorderLayout.CENTER);
        mainDialogPanel.add(tipLabel, BorderLayout.SOUTH);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton confirmButton = new JButton("添加");
        confirmButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        confirmButton.setPreferredSize(new Dimension(100, 32));
        confirmButton.addActionListener(e -> {
            String category = (String) categoryComboBox.getSelectedItem();
            String itemName = (String) itemNameComboBox.getSelectedItem();
            String content = contentArea.getText().trim();
            String applyScoreStr = applyScoreField.getText().trim();
            String materialPath = materialPathField.getText().trim();

            if (category == null || category.equals("请选择类别")) {
                JOptionPane.showMessageDialog(dialog, "请选择类别！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (itemName == null || itemName.equals("请选择项目") || itemName.equals("请先选择类别")) {
                JOptionPane.showMessageDialog(dialog, "请选择项目名称！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入内容描述！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (applyScoreStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入申请学分！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double applyScore;
            try {
                applyScore = Double.parseDouble(applyScoreStr);
                if (applyScore <= 0) {
                    JOptionPane.showMessageDialog(dialog, "申请学分必须大于0！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的学分数字！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 创建学分项
            CreditItem item = new CreditItem();
            item.setCategory(category);
            item.setItemName(itemName);
            item.setContent(content);
            item.setApplyScore(applyScore);
            item.setMaterialPath(materialPath);

            // 添加到表格
            Object[] rowData = {
                category,
                itemName,
                content,
                applyScore,
                materialPath.isEmpty() ? "" : materialPath
            };
            itemsTableModel.addRow(rowData);
            creditItems.add(item);

            // 更新总分
            updateTotalScore();

            dialog.dispose();
        });

        JButton cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        cancelButton.setPreferredSize(new Dimension(100, 32));
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        mainDialogPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainDialogPanel);
        dialog.setVisible(true);
    }

    private void removeSelectedItem() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow >= 0) {
            int choice = JOptionPane.showConfirmDialog(this, "确定要删除选中的学分项吗？",
                    "确认", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                itemsTableModel.removeRow(selectedRow);
                if (selectedRow < creditItems.size()) {
                    creditItems.remove(selectedRow);
                }
                updateTotalScore();
            }
        } else {
            JOptionPane.showMessageDialog(this, "请先选择要删除的学分项！", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateTotalScore() {
        double total = 0.0;
        for (CreditItem item : creditItems) {
            if (item.getApplyScore() != null) {
                total += item.getApplyScore();
            }
        }
        totalScoreField.setText(String.format("%.1f", total));
    }

    private void submitApplication() {
        // 验证指导教师
        TeacherItem selectedTeacher = (TeacherItem) teacherComboBox.getSelectedItem();
        if (selectedTeacher == null || selectedTeacher.teacher == null) {
            JOptionPane.showMessageDialog(this, "请选择指导教师！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 验证学分项
        if (creditItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请至少添加一个学分项！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 确认提交
        int choice = JOptionPane.showConfirmDialog(this,
                "确定要提交学分申请吗？\n申请总分：" + totalScoreField.getText(),
                "确认", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        // 创建申请
        CreditApplication application = new CreditApplication();
        application.setStudentId(currentStudent.getId());
        application.setTeacherId(selectedTeacher.teacher.getId());
        application.setTotalApplyScore(Double.parseDouble(totalScoreField.getText()));
        application.setApplyDate(DateUtil.formatDate(new Date()));
        application.setStatus("PENDING");

        // 提交申请
        int appId = applicationService.createApplication(application, creditItems);
        if (appId > 0) {
            JOptionPane.showMessageDialog(this, "学分申请提交成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "学分申请提交失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 内部类用于教师选择项
    private static class TeacherItem {
        Teacher teacher;
        String displayName;

        TeacherItem(Teacher teacher, String displayName) {
            this.teacher = teacher;
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }
}