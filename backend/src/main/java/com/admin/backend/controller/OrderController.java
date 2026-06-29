package com.admin.backend.controller;

import com.admin.backend.service.OrderService;
import com.admin.backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JwtUtil jwtUtil;

    // 下单：从 token 里取当前用户 ID
    @PostMapping
    public Map<String, Object> create(@RequestHeader("Authorization") String authHeader,
                                      @RequestBody Map<String, Object> body) {
        String token = authHeader.substring(7);
        String username = jwtUtil.getUsernameFromToken(token);
        // 简化：用 username 的 hashCode 作为 userId（实际应查库）
        Long userId = (long) username.hashCode();

        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        orderService.createOrder(userId, items);
        return Map.of("message", "下单成功");
    }

    @GetMapping
    public Object list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) Integer status) {
        return orderService.listOrders(pageNum, pageSize, status);
    }

    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id,
                                            @RequestBody Map<String, Integer> body) {
        orderService.updateStatus(id, body.get("status"));
        return Map.of("message", "状态更新成功");
    }
}
