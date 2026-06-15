package com.university.credit.service;

import com.university.credit.dao.StudentDAO;
import com.university.credit.dao.UserDAO;
import com.university.credit.model.Student;
import com.university.credit.model.User;
import com.university.credit.util.PasswordUtil;

import java.util.List;

/**
 * 学生服务类
 */
public class StudentService {
    private StudentDAO studentDAO = new StudentDAO();
    private UserDAO userDAO = new UserDAO();

    public Student getStudentByUserId(Integer userId) {
        return studentDAO.findByUserId(userId);
    }

    public Student getStudentByNumber(String studentNumber) {
        return studentDAO.findByStudentNumber(studentNumber);
    }

    public boolean addStudent(Student student, User user) {
        // 先创建用户
        user.setPassword(PasswordUtil.encrypt("123456")); // 默认密码
        user.setRole("STUDENT");
        int userId = userDAO.insert(user);
        if (userId > 0) {
            student.setUserId(userId);
            return studentDAO.insert(student) > 0;
        }
        return false;
    }

    public boolean assignAdvisor(Integer studentUserId, Integer teacherUserId) {
        return studentDAO.updateAdvisor(studentUserId, teacherUserId);
    }

    public List<Student> getStudentsByAdvisor(Integer advisorId) {
        return studentDAO.findByAdvisorId(advisorId);
    }

    public List<Student> getAllStudents() {
        return studentDAO.findAll();
    }

    public List<Student> getStudentsByCollege(String college) {
        return studentDAO.findByCollege(college);
    }

    public boolean updateStudent(Student student) {
        return studentDAO.update(student);
    }
}
