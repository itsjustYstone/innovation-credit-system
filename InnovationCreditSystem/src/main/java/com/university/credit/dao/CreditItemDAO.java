package com.university.credit.dao;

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
 * 学分明细数据访问对象
 */
public class CreditItemDAO {

    public CreditItem findById(Integer id) {
        String sql = "SELECT * FROM credit_item WHERE id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanHandler<>(CreditItem.class), id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<CreditItem> findByApplicationId(Integer applicationId) {
        String sql = "SELECT * FROM credit_item WHERE application_id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.query(conn, sql, new BeanListHandler<>(CreditItem.class), applicationId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public int insert(CreditItem item) {
        String sql = "INSERT INTO credit_item (application_id, category, item_name, content, apply_score, approved_score, material_path, remark) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.insert(conn, sql, new ScalarHandler<>(),
                    item.getApplicationId(), item.getCategory(), item.getItemName(),
                    item.getContent(), item.getApplyScore(),
                    item.getApprovedScore() != null ? item.getApprovedScore() : 0,
                    item.getMaterialPath(), item.getRemark());
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public boolean update(CreditItem item) {
        String sql = "UPDATE credit_item SET category=?, item_name=?, content=?, apply_score=?, approved_score=?, material_path=?, remark=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, item.getCategory(), item.getItemName(),
                    item.getContent(), item.getApplyScore(), item.getApprovedScore(),
                    item.getMaterialPath(), item.getRemark(), item.getId()) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM credit_item WHERE id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, id) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteByApplicationId(Integer applicationId) {
        String sql = "DELETE FROM credit_item WHERE application_id = ?";
        try (Connection conn = DBUtil.getConnection()) {
            QueryRunner runner = new QueryRunner();
            return runner.update(conn, sql, applicationId) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
