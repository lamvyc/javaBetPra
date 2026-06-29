package com.admin.backend.service;

import com.admin.backend.entity.OrderInfo;
import com.admin.backend.entity.OrderItem;
import com.admin.backend.entity.Product;
import com.admin.backend.mapper.OrderInfoMapper;
import com.admin.backend.mapper.OrderItemMapper;
import com.admin.backend.mapper.ProductMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Transactional
    public void createOrder(Long userId, List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            throw new RuntimeException("订单商品不能为空");
        }

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // 遍历一次：校验 + 查商品 + 计算总价 + 组装明细
        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(item.get("productId").toString());
            int quantity = Integer.parseInt(item.get("quantity").toString());

            // 数量校验
            if (quantity <= 0) {
                throw new RuntimeException("商品数量必须大于 0");
            }

            Product product = productMapper.selectById(productId);
            if (product == null) {
                throw new RuntimeException("商品不存在: " + productId);
            }
            // status: 1=上架, 0=下架。不允许购买下架商品
            if (product.getStatus() == null || product.getStatus() != 1) {
                throw new RuntimeException("商品已下架: " + product.getName());
            }

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));

            // 先组装 OrderItem，等订单插入后再设置 orderId
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(productId);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(product.getPrice());  // 价格快照
            orderItems.add(orderItem);
        }

        // 插入订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo("ORD" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now()));
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus(0);
        orderInfoMapper.insert(order);

        // 插入明细（此时 order.getId() 已经有值了，MyBatis-Plus 自动回填主键）
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getId());
            orderItemMapper.insert(orderItem);
        }
    }

    public Page<OrderInfo> listOrders(int pageNum, int pageSize, Integer status) {
        Page<OrderInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(OrderInfo::getStatus, status);
        }
        return orderInfoMapper.selectPage(page, wrapper);
    }

    public void updateStatus(Long id, Integer status) {
        OrderInfo order = new OrderInfo();
        order.setId(id);
        order.setStatus(status);
        orderInfoMapper.updateById(order);
    }
}
