package com.aitest.controller;

import com.aitest.dto.CreateProductionOrderRequest;
import com.aitest.service.ProductionOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/production-order")
public class ProductionOrderController {

    @Autowired
    private ProductionOrderService service;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return service.list(orderNo, status, supplierName, startTime, endTime, page, pageSize);
    }

    @GetMapping("/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        return service.detail(id);
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody CreateProductionOrderRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody CreateProductionOrderRequest request) {
        return service.update(id, request);
    }

    @PutMapping("/{id}/submit")
    public Map<String, Object> submit(@PathVariable Long id) {
        return service.submit(id);
    }

    @PutMapping("/{id}/confirm")
    public Map<String, Object> confirm(@PathVariable Long id) {
        return service.confirm(id);
    }

    @PutMapping("/{id}/reject")
    public Map<String, Object> reject(@PathVariable Long id) {
        return service.reject(id);
    }

    @PostMapping("/{id}/upload")
    public Map<String, Object> uploadFile(
            @PathVariable Long id,
            @RequestParam Long scrapLineId,
            @RequestParam String fileType,
            @RequestParam MultipartFile file) {
        return service.uploadFile(id, scrapLineId, fileType, file);
    }
}
