package com.university.credit.service;

import com.university.credit.dao.CreditStandardDAO;
import com.university.credit.model.CreditStandard;

import java.util.List;

/**
 * 学分标准服务类
 */
public class CreditStandardService {
    private CreditStandardDAO standardDAO = new CreditStandardDAO();

    public List<CreditStandard> getAllStandards() {
        return standardDAO.findAll();
    }

    public List<CreditStandard> getStandardsByCategory(String category) {
        return standardDAO.findByCategory(category);
    }

    public CreditStandard getStandardById(Integer id) {
        return standardDAO.findById(id);
    }

    public List<String> getAllCategories() {
        return standardDAO.findAllCategories();
    }

    public boolean addStandard(CreditStandard standard) {
        return standardDAO.insert(standard);
    }

    public boolean updateStandard(CreditStandard standard) {
        return standardDAO.update(standard);
    }

    public boolean deleteStandard(Integer id) {
        return standardDAO.deleteById(id);
    }
}
