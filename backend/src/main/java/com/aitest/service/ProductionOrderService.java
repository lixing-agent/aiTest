package com.aitest.service;

import com.aitest.dto.CreateProductionOrderRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface ProductionOrderService {
    Map<String, Object> list(String orderNo, String status, String supplierName,
                             String startTime, String endTime, int page, int pageSize);

    Map<String, Object> detail(Long id);
    Map<String, Object> create(CreateProductionOrderRequest request);
    Map<String, Object> update(Long id, CreateProductionOrderRequest request);
    Map<String, Object> submit(Long id);
    Map<String, Object> confirm(Long id);
    Map<String, Object> reject(Long id);
    Map<String, Object> uploadFile(Long orderId, Long scrapLineId, String fileType, MultipartFile file);
}
