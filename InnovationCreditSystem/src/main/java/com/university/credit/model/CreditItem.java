package com.university.credit.model;

/**
 * 学分申请明细实体类
 */
public class CreditItem {
    private Integer id;
    private Integer applicationId;
    private String category;
    private String itemName;
    private String content;
    private Double applyScore;
    private Double approvedScore;
    private String materialPath;
    private String remark;
    private String createTime;

    public CreditItem() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getApplicationId() { return applicationId; }
    public void setApplicationId(Integer applicationId) { this.applicationId = applicationId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Double getApplyScore() { return applyScore; }
    public void setApplyScore(Double applyScore) { this.applyScore = applyScore; }

    public Double getApprovedScore() { return approvedScore; }
    public void setApprovedScore(Double approvedScore) { this.approvedScore = approvedScore; }

    public String getMaterialPath() { return materialPath; }
    public void setMaterialPath(String materialPath) { this.materialPath = materialPath; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
