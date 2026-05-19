package com.aitest.mapper;

import com.aitest.entity.ProductionProcessScrapLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductionScrapLineMapper {
    List<ProductionProcessScrapLine> findByOrderId(@Param("orderId") Long orderId);
    int insert(ProductionProcessScrapLine line);
    int deleteByOrderId(@Param("orderId") Long orderId);
}
