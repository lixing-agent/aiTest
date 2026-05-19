package com.aitest.service.impl;

import com.aitest.entity.CategoryConfig;
import com.aitest.mapper.CategoryConfigMapper;
import com.aitest.service.CategoryConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CategoryConfigServiceImpl implements CategoryConfigService {

    @Autowired
    private CategoryConfigMapper mapper;

    @Override
    public List<CategoryConfig> list() {
        return mapper.findAll();
    }

    @Override
    public CategoryConfig getByCode(String categoryCode) {
        return mapper.findByCode(categoryCode);
    }

    @Override
    public Map<String, Object> save(CategoryConfig config) {
        Map<String, Object> result = new HashMap<>();
        CategoryConfig existing = mapper.findByCode(config.getCategoryCode());
        if (existing != null) {
            mapper.update(config);
        } else {
            mapper.insert(config);
        }
        result.put("success", true);
        return result;
    }
}
