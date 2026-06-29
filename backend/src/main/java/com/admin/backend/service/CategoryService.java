package com.admin.backend.service;

import com.admin.backend.entity.Category;
import com.admin.backend.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    // @Cacheable：第一次查数据库，结果存入 Redis；之后同样的请求直接从 Redis 读
    // value="category" 是缓存区名，key="'all'" 是这条缓存的 key
    // Redis 里存的 key 是 "category::all"
    @Cacheable(value = "category", key = "'all'")
    public List<Category> listAll() {
        return categoryMapper.selectList(null);
    }
}
