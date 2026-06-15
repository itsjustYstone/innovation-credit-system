package com.university.credit.dao;

import com.university.credit.model.CreditStandard;
import com.university.credit.util.DBUtil;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 学分标准数据访问对象
 */
public class CreditStandardDAO {

    public CreditStandard findById(Integer id) {
        String sql = "SELECT * FROM credit_standard WHERE id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanHandler<>(CreditStandard.class), id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<CreditStandard> findAll() {
        String sql = "SELECT * FROM credit_standard ORDER BY category, score DESC";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(CreditStandard.class));
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<CreditStandard> findByCategory(String category) {
        String sql = "SELECT * FROM credit_standard WHERE category = ? ORDER BY score DESC";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(CreditStandard.class), category);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<String> findAllCategories() {
        String sql = "SELECT DISTINCT category FROM credit_standard ORDER BY category";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(String.class));
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean insert(CreditStandard standard) {
        String sql = "INSERT INTO credit_standard (category, item_name, level, score, description, max_times) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, standard.getCategory(), standard.getItemName(),
                    standard.getLevel(), standard.getScore(), standard.getDescription(),
                    standard.getMaxTimes()) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(CreditStandard standard) {
        String sql = "UPDATE credit_standard SET category=?, item_name=?, level=?, score=?, description=?, max_times=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, standard.getCategory(), standard.getItemName(),
                    standard.getLevel(), standard.getScore(), standard.getDescription(),
                    standard.getMaxTimes(), standard.getId()) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM credit_standard WHERE id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, id) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
