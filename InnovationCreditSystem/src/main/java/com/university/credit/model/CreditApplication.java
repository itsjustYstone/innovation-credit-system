package com.university.credit.model;

import java.util.List;

/**
 * 学分申请主表实体类
 */
public class CreditApplication {
    private Integer id;
    private String applicationNumber;
    private Integer studentId;
    private Integer teacherId;
    private Double totalApplyScore;
    private Double totalApprovedScore;
    private String grade;
    private String status;  // PENDING, APPROVED, REJECTED
    private String applyDate;
    private String approveDate;
    private String approveOpinion;
    private String createTime;
    private String updateTime;

    // 关联的明细列表
    private List<CreditItem> items;

    // 关联的学生和教师信息
    private String studentName;
    private String studentNumber;
    private String teacherName;

    public CreditApplication() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getApplicationNumber() { return applicationNumber; }
    public void setApplicationNumber(String applicationNumber) { this.applicationNumber = applicationNumber; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public Double getTotalApplyScore() { return totalApplyScore; }
    public void setTotalApplyScore(Double totalApplyScore) { this.totalApplyScore = totalApplyScore; }

    public Double getTotalApprovedScore() { return totalApprovedScore; }
    public void setTotalApprovedScore(Double totalApprovedScore) { this.totalApprovedScore = totalApprovedScore; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getApplyDate() { return applyDate; }
    public void setApplyDate(String applyDate) { this.applyDate = applyDate; }

    public String getApproveDate() { return approveDate; }
    public void setApproveDate(String approveDate) { this.approveDate = approveDate; }

    public String getApproveOpinion() { return approveOpinion; }
    public void setApproveOpinion(String approveOpinion) { this.approveOpinion = approveOpinion; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getUpdateTime() { return updateTime; }
    public void setUpdateTime(String updateTime) { this.updateTime = updateTime; }

    public List<CreditItem> getItems() { return items; }
    public void setItems(List<CreditItem> items) { this.items = items; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public boolean isPending() { return "PENDING".equals(status); }
    public boolean isApproved() { return "APPROVED".equals(status); }
    public boolean isRejected() { return "REJECTED".equals(status); }
}
