package com.admin.backend.controller;

import com.admin.backend.entity.Product;
import com.admin.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Object list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) Long categoryId) {
        return productService.listProducts(pageNum, pageSize, categoryId);
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Product product) {
        productService.save(product);
        return Map.of("message", "新增成功");
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        productService.update(product);
        return Map.of("message", "更新成功");
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        productService.delete(id);
        return Map.of("message", "删除成功");
    }
}
