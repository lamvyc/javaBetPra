package com.admin.backend.service;

import com.admin.backend.entity.Category;
import com.admin.backend.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    // 查所有分类，前端自己组装树结构（或后端组装都可以）
    public List<Category> listAll() {
        return categoryMapper.selectList(null);
    }
}
