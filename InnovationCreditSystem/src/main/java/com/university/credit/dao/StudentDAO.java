package com.university.credit.dao;

import com.university.credit.model.Student;
import com.university.credit.util.DBUtil;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 学生数据访问对象
 */
public class StudentDAO {

    public Student findByUserId(Integer userId) {
        String sql = "SELECT s.*, u.real_name as student_name FROM student s " +
                "LEFT JOIN user u ON s.user_id = u.id WHERE s.user_id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanHandler<>(Student.class), userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Student findByStudentNumber(String studentNumber) {
        String sql = "SELECT s.*, u.real_name as student_name FROM student s " +
                "LEFT JOIN user u ON s.user_id = u.id WHERE s.student_number = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanHandler<>(Student.class), studentNumber);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public int insert(Student student) {
        String sql = "INSERT INTO student (user_id, student_number, grade, major, college, class_name, advisor_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.insert(conn, sql, new ScalarHandler<>(),
                    student.getUserId(), student.getStudentNumber(),
                    student.getGrade(), student.getMajor(), student.getCollege(),
                    student.getClassName(), student.getAdvisorId());
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public boolean updateAdvisor(Integer userId, Integer advisorId) {
        String sql = "UPDATE student SET advisor_id = ? WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, advisorId, userId) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Student> findByAdvisorId(Integer advisorId) {
        String sql = "SELECT s.*, u.real_name as student_name FROM student s " +
                "LEFT JOIN user u ON s.user_id = u.id WHERE s.advisor_id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(Student.class), advisorId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Student> findAll() {
        String sql = "SELECT s.*, u.real_name as student_name, " +
                "a.real_name as advisor_name FROM student s " +
                "LEFT JOIN user u ON s.user_id = u.id " +
                "LEFT JOIN user a ON s.advisor_id = a.id";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(Student.class));
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Student> findByCollege(String college) {
        String sql = "SELECT s.*, u.real_name as student_name, " +
                "a.real_name as advisor_name FROM student s " +
                "LEFT JOIN user u ON s.user_id = u.id " +
                "LEFT JOIN user a ON s.advisor_id = a.id WHERE s.college = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(Student.class), college);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean update(Student student) {
        String sql = "UPDATE student SET grade=?, major=?, college=?, class_name=?, advisor_id=? WHERE user_id=?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, student.getGrade(), student.getMajor(),
                    student.getCollege(), student.getClassName(), student.getAdvisorId(),
                    student.getUserId()) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
