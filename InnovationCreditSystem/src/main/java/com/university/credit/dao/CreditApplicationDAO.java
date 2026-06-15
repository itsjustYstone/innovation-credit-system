package com.university.credit.dao;

import com.university.credit.model.CreditApplication;
import com.university.credit.model.CreditItem;
import com.university.credit.util.DBUtil;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 学分申请数据访问对象
 */
public class CreditApplicationDAO {

    private CreditItemDAO itemDAO = new CreditItemDAO();

    public CreditApplication findById(Integer id) {
        String sql = "SELECT c.*, u.real_name as student_name, u.username as student_number, " +
                "t.real_name as teacher_name FROM credit_application c " +
                "LEFT JOIN user u ON c.student_id = u.id " +
                "LEFT JOIN user t ON c.teacher_id = t.id WHERE c.id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            CreditApplication app = runner.query(conn, sql, new BeanHandler<>(CreditApplication.class), id);
            if (app != null) {
                app.setItems(itemDAO.findByApplicationId(id));
            }
            return app;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public CreditApplication findByApplicationNumber(String applicationNumber) {
        String sql = "SELECT c.*, u.real_name as student_name, u.username as student_number, " +
                "t.real_name as teacher_name FROM credit_application c " +
                "LEFT JOIN user u ON c.student_id = u.id " +
                "LEFT JOIN user t ON c.teacher_id = t.id WHERE c.application_number = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            CreditApplication app = runner.query(conn, sql, new BeanHandler<>(CreditApplication.class), applicationNumber);
            if (app != null) {
                app.setItems(itemDAO.findByApplicationId(app.getId()));
            }
            return app;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public int insert(CreditApplication application) {
        String sql = "INSERT INTO credit_application (application_number, student_id, teacher_id, " +
                "total_apply_score, total_approved_score, grade, status, apply_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            int id = runner.insert(conn, sql, new ScalarHandler<>(),
                    application.getApplicationNumber(), application.getStudentId(),
                    application.getTeacherId(), application.getTotalApplyScore(),
                    application.getTotalApprovedScore() != null ? application.getTotalApprovedScore() : 0,
                    application.getGrade(), application.getStatus() != null ? application.getStatus() : "PENDING",
                    application.getApplyDate());
            return id;
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public boolean update(CreditApplication application) {
        String sql = "UPDATE credit_application SET total_apply_score=?, total_approved_score=?, " +
                "grade=?, status=?, approve_date=?, approve_opinion=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, application.getTotalApplyScore(),
                    application.getTotalApprovedScore(), application.getGrade(),
                    application.getStatus(), application.getApproveDate(),
                    application.getApproveOpinion(), application.getId()) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<CreditApplication> findByStudentId(Integer studentId) {
        String sql = "SELECT c.*, u.real_name as student_name, u.username as student_number, " +
                "t.real_name as teacher_name FROM credit_application c " +
                "LEFT JOIN user u ON c.student_id = u.id " +
                "LEFT JOIN user t ON c.teacher_id = t.id WHERE c.student_id = ? ORDER BY c.apply_date DESC";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(CreditApplication.class), studentId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<CreditApplication> findByTeacherId(Integer teacherId) {
        String sql = "SELECT c.*, u.real_name as student_name, u.username as student_number, " +
                "t.real_name as teacher_name FROM credit_application c " +
                "LEFT JOIN user u ON c.student_id = u.id " +
                "LEFT JOIN user t ON c.teacher_id = t.id WHERE c.teacher_id = ? ORDER BY c.apply_date DESC";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(CreditApplication.class), teacherId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<CreditApplication> findPendingByTeacherId(Integer teacherId) {
        String sql = "SELECT c.*, u.real_name as student_name, u.username as student_number, " +
                "t.real_name as teacher_name FROM credit_application c " +
                "LEFT JOIN user u ON c.student_id = u.id " +
                "LEFT JOIN user t ON c.teacher_id = t.id WHERE c.teacher_id = ? AND c.status = 'PENDING' ORDER BY c.apply_date DESC";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(CreditApplication.class), teacherId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<CreditApplication> findAll() {
        String sql = "SELECT c.*, u.real_name as student_name, u.username as student_number, " +
                "t.real_name as teacher_name FROM credit_application c " +
                "LEFT JOIN user u ON c.student_id = u.id " +
                "LEFT JOIN user t ON c.teacher_id = t.id ORDER BY c.apply_date DESC";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(CreditApplication.class));
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<CreditApplication> findByStatus(String status) {
        String sql = "SELECT c.*, u.real_name as student_name, u.username as student_number, " +
                "t.real_name as teacher_name FROM credit_application c " +
                "LEFT JOIN user u ON c.student_id = u.id " +
                "LEFT JOIN user t ON c.teacher_id = t.id WHERE c.status = ? ORDER BY c.apply_date DESC";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(CreditApplication.class), status);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<CreditApplication> findByGrade(String grade) {
        String sql = "SELECT c.*, u.real_name as student_name, u.username as student_number, " +
                "t.real_name as teacher_name FROM credit_application c " +
                "LEFT JOIN user u ON c.student_id = u.id " +
                "LEFT JOIN user t ON c.teacher_id = t.id WHERE c.grade = ? ORDER BY c.apply_date DESC";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(CreditApplication.class), grade);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<CreditApplication> searchByStudent(Integer teacherId, String keyword) {
        String sql = "SELECT c.*, u.real_name as student_name, u.username as student_number, " +
                "t.real_name as teacher_name FROM credit_application c " +
                "LEFT JOIN user u ON c.student_id = u.id " +
                "LEFT JOIN user t ON c.teacher_id = t.id " +
                "WHERE c.teacher_id = ? AND (u.real_name LIKE ? OR u.username LIKE ? OR s.grade LIKE ?) ORDER BY c.apply_date DESC";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            String likeKeyword = "%" + keyword + "%";
            return runner.query(conn, sql, new BeanListHandler<>(CreditApplication.class),
                    teacherId, likeKeyword, likeKeyword, likeKeyword);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM credit_application WHERE id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, id) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countByStudentId(Integer studentId) {
        String sql = "SELECT COUNT(*) FROM credit_application WHERE student_id = ? AND status = 'APPROVED'";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            Long count = runner.query(conn, sql, new ScalarHandler<>(), studentId);
            return count != null ? count.intValue() : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public Double sumApprovedScoreByStudentId(Integer studentId) {
        String sql = "SELECT SUM(total_approved_score) FROM credit_application WHERE student_id = ? AND status = 'APPROVED'";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            Double sum = runner.query(conn, sql, new ScalarHandler<>(), studentId);
            return sum != null ? sum : 0.0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0.0;
        }
    }
}
