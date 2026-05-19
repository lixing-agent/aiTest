package com.aitest.service;

import com.aitest.entity.CategoryConfig;

import java.util.List;
import java.util.Map;

public interface CategoryConfigService {
    List<CategoryConfig> list();
    CategoryConfig getByCode(String categoryCode);
    Map<String, Object> save(CategoryConfig config);
}
