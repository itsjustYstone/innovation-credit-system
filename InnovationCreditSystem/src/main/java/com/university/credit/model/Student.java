package com.university.credit.model;

/**
 * 学生扩展信息实体类
 */
public class Student {
    private Integer id;
    private Integer userId;
    private String studentNumber;
    private String grade;
    private String major;
    private String college;
    private String className;
    private Integer advisorId;
    private String createTime;
    private String updateTime;

    // 关联的用户信息
    private String studentName;
    private String advisorName;

    public Student() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public Integer getAdvisorId() { return advisorId; }
    public void setAdvisorId(Integer advisorId) { this.advisorId = advisorId; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getUpdateTime() { return updateTime; }
    public void setUpdateTime(String updateTime) { this.updateTime = updateTime; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getAdvisorName() { return advisorName; }
    public void setAdvisorName(String advisorName) { this.advisorName = advisorName; }
}
