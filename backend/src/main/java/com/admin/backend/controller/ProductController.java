package com.admin.backend.controller;

import com.admin.backend.common.Result;
import com.admin.backend.entity.Product;
import com.admin.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Result<Object> list(@RequestParam(defaultValue = "1") int pageNum,
                               @RequestParam(defaultValue = "10") int pageSize,
                               @RequestParam(required = false) Long categoryId) {
        return Result.ok(productService.listProducts(pageNum, pageSize, categoryId));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Product product) {
        productService.save(product);
        return Result.ok("新增成功");
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        productService.update(product);
        return Result.ok("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.ok("删除成功");
    }
}
