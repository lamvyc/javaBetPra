package com.admin.backend.controller;

import com.admin.backend.mapper.SysUserMapper;
import com.admin.backend.entity.SysUser;
import com.admin.backend.service.ApprovalService;
import com.admin.backend.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysUserMapper userMapper;

    // 从 token 解析出当前用户对象
    private SysUser getCurrentUser(String authHeader) {
        String token = authHeader.substring(7);
        String username = jwtUtil.getUsernameFromToken(token);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return userMapper.selectOne(wrapper);
    }

    // POST /api/approvals  发起申请
    @PostMapping
    public Map<String, Object> submit(@RequestHeader("Authorization") String authHeader,
                                      @RequestBody Map<String, String> body) {
        SysUser user = getCurrentUser(authHeader);
        approvalService.submit(user.getId(), body.get("title"), body.get("content"));
        return Map.of("message", "申请提交成功");
    }

    // GET /api/approvals/my  我的申请
    @GetMapping("/my")
    public Object listMine(@RequestHeader("Authorization") String authHeader,
                           @RequestParam(defaultValue = "1") int pageNum,
                           @RequestParam(defaultValue = "10") int pageSize) {
        SysUser user = getCurrentUser(authHeader);
        return approvalService.listMine(pageNum, pageSize, user.getId());
    }

    // GET /api/approvals/{id}/logs  审批历史
    @GetMapping("/{id}/logs")
    public Object logs(@PathVariable Long id) {
        return approvalService.listLogs(id);
    }

    // GET /api/approvals  所有申请（管理员）
    @GetMapping
    public Object listAll(@RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) Integer status) {
        return approvalService.listAll(pageNum, pageSize, status);
    }

    // PUT /api/approvals/{id}/approve  审批通过
    @PutMapping("/{id}/approve")
    public Map<String, Object> approve(@PathVariable Long id,
                                       @RequestHeader("Authorization") String authHeader) {
        SysUser user = getCurrentUser(authHeader);
        approvalService.approve(id, user.getId());
        return Map.of("message", "审批通过");
    }

    // PUT /api/approvals/{id}/reject  打回
    @PutMapping("/{id}/reject")
    public Map<String, Object> reject(@PathVariable Long id,
                                      @RequestHeader("Authorization") String authHeader,
                                      @RequestBody Map<String, String> body) {
        SysUser user = getCurrentUser(authHeader);
        approvalService.reject(id, user.getId(), body.get("comment"));
        return Map.of("message", "已打回");
    }
}
