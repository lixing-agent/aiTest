package com.aitest.service.impl;

import com.aitest.dto.CreateProductionOrderRequest;
import com.aitest.entity.ProductionProcessAttachment;
import com.aitest.entity.ProductionProcessOrder;
import com.aitest.entity.ProductionProcessScrapLine;
import com.aitest.mapper.ProductionAttachmentMapper;
import com.aitest.mapper.ProductionOrderMapper;
import com.aitest.mapper.ProductionScrapLineMapper;
import com.aitest.service.ProductionOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ProductionOrderServiceImpl implements ProductionOrderService {

    @Autowired
    private ProductionOrderMapper orderMapper;

    @Autowired
    private ProductionScrapLineMapper scrapLineMapper;

    @Autowired
    private ProductionAttachmentMapper attachmentMapper;

    @Value("${file.upload-dir:uploads/production-order}")
    private String uploadDir;

    @Override
    public Map<String, Object> list(String orderNo, String status, String supplierName,
                                    String startTime, String endTime, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<ProductionProcessOrder> list = orderMapper.findList(orderNo, status, supplierName, startTime, endTime, offset, pageSize);
        int total = orderMapper.countList(orderNo, status, supplierName, startTime, endTime);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public Map<String, Object> detail(Long id) {
        Map<String, Object> result = new LinkedHashMap<>();
        ProductionProcessOrder order = orderMapper.findById(id);
        if (order == null) {
            result.put("success", false);
            result.put("message", "工单不存在");
            return result;
        }
        List<ProductionProcessScrapLine> lines = scrapLineMapper.findByOrderId(id);
        List<ProductionProcessAttachment> attachments = attachmentMapper.findByOrderId(id);

        result.put("success", true);
        result.put("order", order);
        result.put("scrapLines", lines);
        result.put("attachments", attachments);
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> create(CreateProductionOrderRequest request) {
        Map<String, Object> result = new LinkedHashMap<>();

        ProductionProcessOrder order = new ProductionProcessOrder();
        order.setOrderNo(generateOrderNo());
        order.setStatus("待提交");
        order.setSupplierName(request.getSupplierName());
        order.setSupplierCode(request.getSupplierCode());
        order.setRemark(request.getRemark());
        order.setCreatorType("supplier");
        order.setCreatorName(request.getCreatorName());
        orderMapper.insert(order);

        if (request.getScrapLines() != null) {
            for (int i = 0; i < request.getScrapLines().size(); i++) {
                CreateProductionOrderRequest.ScrapLineItem item = request.getScrapLines().get(i);
                ProductionProcessScrapLine line = new ProductionProcessScrapLine();
                line.setOrderId(order.getId());
                line.setLineNo(i + 1);
                line.setCategoryCode(item.getCategoryCode());
                line.setCategoryName(item.getCategoryName());
                scrapLineMapper.insert(line);
            }
        }

        result.put("success", true);
        result.put("id", order.getId());
        result.put("orderNo", order.getOrderNo());
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> update(Long id, CreateProductionOrderRequest request) {
        Map<String, Object> result = new LinkedHashMap<>();
        ProductionProcessOrder order = orderMapper.findById(id);
        if (order == null || !"待提交".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "仅待提交状态的工单可编辑");
            return result;
        }

        order.setSupplierName(request.getSupplierName());
        order.setSupplierCode(request.getSupplierCode());
        order.setRemark(request.getRemark());
        orderMapper.update(order);

        scrapLineMapper.deleteByOrderId(id);
        attachmentMapper.deleteByOrderId(id);

        if (request.getScrapLines() != null) {
            for (int i = 0; i < request.getScrapLines().size(); i++) {
                CreateProductionOrderRequest.ScrapLineItem item = request.getScrapLines().get(i);
                ProductionProcessScrapLine line = new ProductionProcessScrapLine();
                line.setOrderId(id);
                line.setLineNo(i + 1);
                line.setCategoryCode(item.getCategoryCode());
                line.setCategoryName(item.getCategoryName());
                scrapLineMapper.insert(line);
            }
        }

        result.put("success", true);
        return result;
    }

    @Override
    public Map<String, Object> submit(Long id) {
        Map<String, Object> result = new LinkedHashMap<>();
        ProductionProcessOrder order = orderMapper.findById(id);
        if (order == null || !"待提交".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "仅待提交状态的工单可提交");
            return result;
        }
        orderMapper.updateStatus(id, "待确认");
        result.put("success", true);
        return result;
    }

    @Override
    public Map<String, Object> confirm(Long id) {
        Map<String, Object> result = new LinkedHashMap<>();
        ProductionProcessOrder order = orderMapper.findById(id);
        if (order == null || !"待确认".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "仅待确认状态的工单可确认");
            return result;
        }
        orderMapper.updateStatus(id, "已完成");
        result.put("success", true);
        return result;
    }

    @Override
    public Map<String, Object> reject(Long id) {
        Map<String, Object> result = new LinkedHashMap<>();
        ProductionProcessOrder order = orderMapper.findById(id);
        if (order == null || !"待确认".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "仅待确认状态的工单可拒绝");
            return result;
        }
        orderMapper.updateStatus(id, "待提交");
        result.put("success", true);
        return result;
    }

    @Override
    public Map<String, Object> uploadFile(Long orderId, Long scrapLineId, String fileType, MultipartFile file) {
        Map<String, Object> result = new LinkedHashMap<>();

        int count = attachmentMapper.countByLineAndType(scrapLineId, fileType);
        if (count >= 2) {
            result.put("success", false);
            result.put("message", "该类型文件最多上传2个");
            return result;
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            result.put("success", false);
            result.put("message", "文件大小不能超过5M");
            return result;
        }

        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String savedName = UUID.randomUUID().toString() + ext;

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            file.transferTo(new File(dir, savedName));
        } catch (IOException e) {
            result.put("success", false);
            result.put("message", "文件上传失败");
            return result;
        }

        ProductionProcessAttachment attachment = new ProductionProcessAttachment();
        attachment.setOrderId(orderId);
        attachment.setScrapLineId(scrapLineId);
        attachment.setFileType(fileType);
        attachment.setFileName(originalName);
        attachment.setFilePath(savedName);
        attachment.setFileSize(file.getSize());
        attachmentMapper.insert(attachment);

        result.put("success", true);
        result.put("attachment", attachment);
        return result;
    }

    private String generateOrderNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int count = orderMapper.countToday() + 1;
        return String.format("SC-%s-%04d", date, count);
    }
}
