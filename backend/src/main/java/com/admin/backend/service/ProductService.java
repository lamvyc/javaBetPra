package com.admin.backend.service;

import com.admin.backend.entity.Product;
import com.admin.backend.mapper.ProductMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    // 缓存商品列表。key 里拼上分页参数和分类 ID，保证不同查询条件各自缓存
    // #pageNum 是 SpEL 表达式，表示取参数 pageNum 的值
    @Cacheable(value = "product", key = "#pageNum + '-' + #pageSize + '-' + #categoryId")
    public Page<Product> listProducts(int pageNum, int pageSize, Long categoryId) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        return productMapper.selectPage(page, wrapper);
    }

    // @CacheEvict：数据变了就清除缓存，下次查询重新从数据库读
    // allEntries=true 表示清除 "product" 这个缓存区里的所有 key
    @CacheEvict(value = "product", allEntries = true)
    public void save(Product product) {
        productMapper.insert(product);
    }

    @CacheEvict(value = "product", allEntries = true)
    public void update(Product product) {
        productMapper.updateById(product);
    }

    @CacheEvict(value = "product", allEntries = true)
    public void delete(Long id) {
        productMapper.deleteById(id);
    }
}
