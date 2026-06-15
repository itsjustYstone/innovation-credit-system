package com.university.credit.service;

import com.university.credit.dao.UserDAO;
import com.university.credit.model.User;
import com.university.credit.util.PasswordUtil;

import java.util.List;

/**
 * 用户服务类
 */
public class UserService {
    private UserDAO userDAO = new UserDAO();

    public User login(String username, String password) {
        User user = userDAO.findByUsername(username);
        if (user != null && user.getStatus() == 1) {
            // 使用MD5验证密码
            if (PasswordUtil.verify(password, user.getPassword())) {
                return user;
            }
        }
        return null;
    }

    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userDAO.findById(userId);
        if (user != null && PasswordUtil.verify(oldPassword, user.getPassword())) {
            String encryptedNew = PasswordUtil.encrypt(newPassword);
            return userDAO.updatePassword(userId, encryptedNew);
        }
        return false;
    }

    public boolean resetPassword(Integer userId, String newPassword) {
        String encrypted = PasswordUtil.encrypt(newPassword);
        return userDAO.updatePassword(userId, encrypted);
    }

    public boolean updateUserInfo(User user) {
        return userDAO.updateUserInfo(user);
    }

    public User getUserById(Integer id) {
        return userDAO.findById(id);
    }

    public List<User> getTeachers() {
        return userDAO.findByRole("TEACHER");
    }

    public List<User> getStudents() {
        return userDAO.findByRole("STUDENT");
    }

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    public int registerUser(User user) {
        user.setPassword(PasswordUtil.encrypt(user.getPassword()));
        return userDAO.insert(user);
    }

    public boolean disableUser(Integer userId) {
        return userDAO.deleteById(userId);
    }
}
