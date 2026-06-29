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

    // @Transactional：下单是多步操作（插订单+插订单明细），必须全部成功或全部回滚
    @Transactional
    public void createOrder(Long userId, List<Map<String, Object>> items) {
        BigDecimal total = BigDecimal.ZERO;

        // 先算总金额，同时收集订单明细
        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(item.get("productId").toString());
            int quantity = Integer.parseInt(item.get("quantity").toString());
            Product product = productMapper.selectById(productId);
            if (product == null) throw new RuntimeException("商品不存在: " + productId);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        }

        // 生成订单
        OrderInfo order = new OrderInfo();
        // 用时间戳生成订单号，确保唯一
        order.setOrderNo("ORD" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now()));
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus(0);
        orderInfoMapper.insert(order);

        // 插入订单明细（记录每个商品当时的价格）
        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(item.get("productId").toString());
            int quantity = Integer.parseInt(item.get("quantity").toString());
            Product product = productMapper.selectById(productId);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(productId);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(product.getPrice());  // 价格快照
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
