package com.aitest.mapper;

import com.aitest.entity.CategoryConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CategoryConfigMapper {
    List<CategoryConfig> findAll();
    CategoryConfig findByCode(@Param("categoryCode") String categoryCode);
    int insert(CategoryConfig config);
    int update(CategoryConfig config);
}
