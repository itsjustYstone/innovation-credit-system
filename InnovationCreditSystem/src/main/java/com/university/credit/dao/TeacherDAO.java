package com.university.credit.dao;

import com.university.credit.model.Teacher;
import com.university.credit.util.DBUtil;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 教师数据访问对象
 */
public class TeacherDAO {

    public Teacher findByUserId(Integer userId) {
        String sql = "SELECT t.*, u.real_name as teacher_name FROM teacher t " +
                "LEFT JOIN user u ON t.user_id = u.id WHERE t.user_id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanHandler<>(Teacher.class), userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Teacher findByTeacherNumber(String teacherNumber) {
        String sql = "SELECT t.*, u.real_name as teacher_name FROM teacher t " +
                "LEFT JOIN user u ON t.user_id = u.id WHERE t.teacher_number = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanHandler<>(Teacher.class), teacherNumber);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public int insert(Teacher teacher) {
        String sql = "INSERT INTO teacher (user_id, teacher_number, title, college, research_area) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.insert(conn, sql, new ScalarHandler<>(),
                    teacher.getUserId(), teacher.getTeacherNumber(),
                    teacher.getTitle(), teacher.getCollege(), teacher.getResearchArea());
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<Teacher> findAll() {
        String sql = "SELECT t.*, u.real_name as teacher_name FROM teacher t " +
                "LEFT JOIN user u ON t.user_id = u.id";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(Teacher.class));
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Teacher> findByCollege(String college) {
        String sql = "SELECT t.*, u.real_name as teacher_name FROM teacher t " +
                "LEFT JOIN user u ON t.user_id = u.id WHERE t.college = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(Teacher.class), college);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean update(Teacher teacher) {
        String sql = "UPDATE teacher SET title=?, college=?, research_area=? WHERE user_id=?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, teacher.getTitle(), teacher.getCollege(),
                    teacher.getResearchArea(), teacher.getUserId()) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
