package com.aitest.controller;

import com.aitest.entity.CategoryConfig;
import com.aitest.service.CategoryConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/category-config")
public class CategoryConfigController {

    @Autowired
    private CategoryConfigService service;

    @GetMapping("/list")
    public List<CategoryConfig> list() {
        return service.list();
    }

    @GetMapping("/{categoryCode}")
    public CategoryConfig getByCode(@PathVariable String categoryCode) {
        return service.getByCode(categoryCode);
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody CategoryConfig config) {
        return service.save(config);
    }

    @GetMapping("/select-options")
    public List<Map<String, Object>> selectOptions() {
        List<Map<String, Object>> options = new ArrayList<>();
        for (CategoryConfig c : service.list()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("code", c.getCategoryCode());
            item.put("name", c.getCategoryName());
            item.put("handoverFormRequired", c.getHandoverFormRequired());
            item.put("applicationFormRequired", c.getApplicationFormRequired());
            item.put("scrapRecordRequired", c.getScrapRecordRequired());
            item.put("inventoryLedgerRequired", c.getInventoryLedgerRequired());
            options.add(item);
        }
        return options;
    }
}
