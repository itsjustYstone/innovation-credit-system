package com.university.credit.service;

import com.university.credit.dao.CreditApplicationDAO;
import com.university.credit.dao.CreditItemDAO;
import com.university.credit.model.CreditApplication;
import com.university.credit.model.CreditItem;

import java.util.List;

/**
 * 学分申请服务类
 */
public class CreditApplicationService {
    private CreditApplicationDAO applicationDAO = new CreditApplicationDAO();
    private CreditItemDAO itemDAO = new CreditItemDAO();

    public int createApplication(CreditApplication application, List<CreditItem> items) {
        int appId = applicationDAO.insert(application);
        if (appId > 0 && items != null) {
            for (CreditItem item : items) {
                item.setApplicationId(appId);
                itemDAO.insert(item);
            }
        }
        return appId;
    }

    public boolean approveApplication(CreditApplication application, List<CreditItem> approvedItems) {
        // 更新申请主表
        boolean success = applicationDAO.update(application);
        if (success && approvedItems != null) {
            // 更新每个明细项的认定学分
            for (CreditItem item : approvedItems) {
                itemDAO.update(item);
            }
        }
        return success;
    }

    public CreditApplication getApplicationById(Integer id) {
        return applicationDAO.findById(id);
    }

    public CreditApplication getApplicationByNumber(String number) {
        return applicationDAO.findByApplicationNumber(number);
    }

    public List<CreditApplication> getApplicationsByStudent(Integer studentId) {
        return applicationDAO.findByStudentId(studentId);
    }

    public List<CreditApplication> getApplicationsByTeacher(Integer teacherId) {
        return applicationDAO.findByTeacherId(teacherId);
    }

    public List<CreditApplication> getPendingApplicationsByTeacher(Integer teacherId) {
        return applicationDAO.findPendingByTeacherId(teacherId);
    }

    public List<CreditApplication> getAllApplications() {
        return applicationDAO.findAll();
    }

    public List<CreditApplication> getApplicationsByStatus(String status) {
        return applicationDAO.findByStatus(status);
    }

    public List<CreditApplication> getApplicationsByGrade(String grade) {
        return applicationDAO.findByGrade(grade);
    }

    public List<CreditApplication> searchByStudent(Integer teacherId, String keyword) {
        return applicationDAO.searchByStudent(teacherId, keyword);
    }

    public int countApprovedByStudent(Integer studentId) {
        return applicationDAO.countByStudentId(studentId);
    }

    public double sumApprovedScoreByStudent(Integer studentId) {
        return applicationDAO.sumApprovedScoreByStudentId(studentId);
    }

    /**
     * 计算成绩等级
     * 单项4分及以上，或两项3分及以上或总分7分及以上 -> 优秀
     * 单项3分及以上或总分6分及以上 -> 良好
     * 总分5分及以上 -> 中等
     * 总分4分及以上 -> 及格
     * 总分4分以下 -> 不及格
     */
    public String calculateGrade(List<CreditItem> items, double totalScore) {
        if (items == null || items.isEmpty()) {
            return totalScore >= 7 ? "优秀" : totalScore >= 6 ? "良好" :
                   totalScore >= 5 ? "中等" : totalScore >= 4 ? "及格" : "不及格";
        }

        // 检查是否有单项4分及以上
        for (CreditItem item : items) {
            if (item.getApprovedScore() != null && item.getApprovedScore() >= 4) {
                return "优秀";
            }
        }

        // 检查是否有两项3分及以上
        int count3Plus = 0;
        for (CreditItem item : items) {
            if (item.getApprovedScore() != null && item.getApprovedScore() >= 3) {
                count3Plus++;
            }
        }
        if (count3Plus >= 2) {
            return "优秀";
        }

        // 总分7分及以上
        if (totalScore >= 7) {
            return "优秀";
        }

        // 单项3分及以上或总分6分及以上
        if (totalScore >= 6) {
            return "良好";
        }
        for (CreditItem item : items) {
            if (item.getApprovedScore() != null && item.getApprovedScore() >= 3) {
                return "良好";
            }
        }

        // 总分5分及以上
        if (totalScore >= 5) {
            return "中等";
        }

        // 总分4分及以上
        if (totalScore >= 4) {
            return "及格";
        }

        return "不及格";
    }
}
