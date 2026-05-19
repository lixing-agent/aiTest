package com.aitest.entity;

import java.time.LocalDateTime;

public class CategoryConfig {
    private Long id;
    private String categoryCode;
    private String categoryName;
    private Integer handoverFormRequired;
    private Integer applicationFormRequired;
    private Integer scrapRecordRequired;
    private Integer inventoryLedgerRequired;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Integer getHandoverFormRequired() { return handoverFormRequired; }
    public void setHandoverFormRequired(Integer handoverFormRequired) { this.handoverFormRequired = handoverFormRequired; }
    public Integer getApplicationFormRequired() { return applicationFormRequired; }
    public void setApplicationFormRequired(Integer applicationFormRequired) { this.applicationFormRequired = applicationFormRequired; }
    public Integer getScrapRecordRequired() { return scrapRecordRequired; }
    public void setScrapRecordRequired(Integer scrapRecordRequired) { this.scrapRecordRequired = scrapRecordRequired; }
    public Integer getInventoryLedgerRequired() { return inventoryLedgerRequired; }
    public void setInventoryLedgerRequired(Integer inventoryLedgerRequired) { this.inventoryLedgerRequired = inventoryLedgerRequired; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
