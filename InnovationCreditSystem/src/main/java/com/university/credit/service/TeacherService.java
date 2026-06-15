package com.university.credit.service;

import com.university.credit.dao.TeacherDAO;
import com.university.credit.dao.UserDAO;
import com.university.credit.model.Teacher;
import com.university.credit.model.User;
import com.university.credit.util.PasswordUtil;

import java.util.List;

/**
 * 教师服务类
 */
public class TeacherService {
    private TeacherDAO teacherDAO = new TeacherDAO();
    private UserDAO userDAO = new UserDAO();

    public Teacher getTeacherByUserId(Integer userId) {
        return teacherDAO.findByUserId(userId);
    }

    public Teacher getTeacherByNumber(String teacherNumber) {
        return teacherDAO.findByTeacherNumber(teacherNumber);
    }

    public boolean addTeacher(Teacher teacher, User user) {
        user.setPassword(PasswordUtil.encrypt("123456")); // 默认密码
        user.setRole("TEACHER");
        int userId = userDAO.insert(user);
        if (userId > 0) {
            teacher.setUserId(userId);
            return teacherDAO.insert(teacher) > 0;
        }
        return false;
    }

    public List<Teacher> getAllTeachers() {
        return teacherDAO.findAll();
    }

    public List<Teacher> getTeachersByCollege(String college) {
        return teacherDAO.findByCollege(college);
    }

    public boolean updateTeacher(Teacher teacher) {
        return teacherDAO.update(teacher);
    }
}
