package com.aitest.mapper;

import com.aitest.entity.ProductionProcessAttachment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductionAttachmentMapper {
    List<ProductionProcessAttachment> findByOrderId(@Param("orderId") Long orderId);
    List<ProductionProcessAttachment> findByLineId(@Param("scrapLineId") Long scrapLineId);
    int insert(ProductionProcessAttachment attachment);
    int deleteByOrderId(@Param("orderId") Long orderId);
    int countByLineAndType(@Param("scrapLineId") Long scrapLineId, @Param("fileType") String fileType);
}
