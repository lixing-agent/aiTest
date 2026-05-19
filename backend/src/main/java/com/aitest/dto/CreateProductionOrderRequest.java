package com.aitest.dto;

import java.util.List;

public class CreateProductionOrderRequest {
    private String supplierName;
    private String supplierCode;
    private String remark;
    private String creatorName;
    private List<ScrapLineItem> scrapLines;

    public static class ScrapLineItem {
        private String categoryCode;
        private String categoryName;
        public String getCategoryCode() { return categoryCode; }
        public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getSupplierCode() { return supplierCode; }
    public void setSupplierCode(String supplierCode) { this.supplierCode = supplierCode; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public List<ScrapLineItem> getScrapLines() { return scrapLines; }
    public void setScrapLines(List<ScrapLineItem> scrapLines) { this.scrapLines = scrapLines; }
}
