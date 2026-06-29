package com.admin.backend.controller;

import com.admin.backend.common.Result;
import com.admin.backend.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public Result<Object> list() {
        return Result.ok(categoryService.listAll());
    }
}
