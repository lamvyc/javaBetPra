package com.admin.backend.controller;

import com.admin.backend.common.Result;
import com.admin.backend.entity.SysUser;
import com.admin.backend.mapper.SysUserMapper;
import com.admin.backend.service.OrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private SysUserMapper userMapper;

    // 从 Spring Security 上下文里取当前登录用户名，再查库得到 userId
    // SecurityContextHolder 是 Spring Security 存储当前登录用户的地方
    // JwtAuthFilter 在每次请求时已经把用户信息放进去了
    private Long getCurrentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user.getId();
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> body) {
        Long userId = getCurrentUserId();
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        orderService.createOrder(userId, items);
        return Result.ok("下单成功");
    }

    @GetMapping
    public Result<Object> list(@RequestParam(defaultValue = "1") int pageNum,
                               @RequestParam(defaultValue = "10") int pageSize,
                               @RequestParam(required = false) Integer status) {
        return Result.ok(orderService.listOrders(pageNum, pageSize, status));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @RequestBody Map<String, Integer> body) {
        orderService.updateStatus(id, body.get("status"));
        return Result.ok("状态更新成功");
    }
}
