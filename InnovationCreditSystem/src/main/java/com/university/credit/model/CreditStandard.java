package com.university.credit.model;

/**
 * 学分认证标准实体类
 */
public class CreditStandard {
    private Integer id;
    private String category;
    private String itemName;
    private String level;
    private Double score;
    private String description;
    private Integer maxTimes;
    private String createTime;
    private String updateTime;

    public CreditStandard() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getMaxTimes() { return maxTimes; }
    public void setMaxTimes(Integer maxTimes) { this.maxTimes = maxTimes; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getUpdateTime() { return updateTime; }
    public void setUpdateTime(String updateTime) { this.updateTime = updateTime; }
}
