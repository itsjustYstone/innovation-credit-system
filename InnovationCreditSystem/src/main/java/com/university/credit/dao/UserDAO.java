package com.university.credit.dao;

import com.university.credit.model.User;
import com.university.credit.util.DBUtil;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 用户数据访问对象
 */
public class UserDAO {

    public User findByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanHandler<>(User.class), username);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public User findById(Integer id) {
        String sql = "SELECT * FROM user WHERE id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanHandler<>(User.class), id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean updatePassword(Integer userId, String newPassword) {
        String sql = "UPDATE user SET password = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, newPassword, userId) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateUserInfo(User user) {
        String sql = "UPDATE user SET real_name=?, gender=?, phone=?, email=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, user.getRealName(), user.getGender(),
                    user.getPhone(), user.getEmail(), user.getId()) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int insert(User user) {
        String sql = "INSERT INTO user (username, password, real_name, role, gender, phone, email, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.insert(conn, sql, new ScalarHandler<>(),
                    user.getUsername(), user.getPassword(), user.getRealName(),
                    user.getRole(), user.getGender(), user.getPhone(),
                    user.getEmail(), user.getStatus() != null ? user.getStatus() : 1);
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<User> findByRole(String role) {
        String sql = "SELECT * FROM user WHERE role = ? AND status = 1";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(User.class), role);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM user WHERE status = 1";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(User.class));
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean deleteById(Integer id) {
        String sql = "UPDATE user SET status = 0 WHERE id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, id) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
