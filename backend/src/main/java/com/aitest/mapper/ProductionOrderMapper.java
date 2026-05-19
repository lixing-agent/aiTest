package com.aitest.mapper;

import com.aitest.entity.ProductionProcessOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductionOrderMapper {
    List<ProductionProcessOrder> findList(@Param("orderNo") String orderNo,
                                           @Param("status") String status,
                                           @Param("supplierName") String supplierName,
                                           @Param("startTime") String startTime,
                                           @Param("endTime") String endTime,
                                           @Param("offset") int offset,
                                           @Param("pageSize") int pageSize);

    int countList(@Param("orderNo") String orderNo,
                  @Param("status") String status,
                  @Param("supplierName") String supplierName,
                  @Param("startTime") String startTime,
                  @Param("endTime") String endTime);

    ProductionProcessOrder findById(@Param("id") Long id);
    ProductionProcessOrder findByOrderNo(@Param("orderNo") String orderNo);
    int insert(ProductionProcessOrder order);
    int update(ProductionProcessOrder order);
    int updateStatus(@Param("id") Long id, @Param("status") String status);
    int countToday();
}
