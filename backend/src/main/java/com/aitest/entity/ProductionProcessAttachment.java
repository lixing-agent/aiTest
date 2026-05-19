package com.aitest.entity;

import java.time.LocalDateTime;

public class ProductionProcessAttachment {
    private Long id;
    private Long orderId;
    private Long scrapLineId;
    private String fileType;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getScrapLineId() { return scrapLineId; }
    public void setScrapLineId(Long scrapLineId) { this.scrapLineId = scrapLineId; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
