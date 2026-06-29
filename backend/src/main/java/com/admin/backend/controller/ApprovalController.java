package com.admin.backend.controller;

import com.admin.backend.common.Result;
import com.admin.backend.entity.SysUser;
import com.admin.backend.mapper.SysUserMapper;
import com.admin.backend.service.ApprovalService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private SysUserMapper userMapper;

    // 从 Spring Security 上下文里取当前用户（JwtAuthFilter 已经解析 token 放进去了）
    private SysUser getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return userMapper.selectOne(wrapper);
    }

    @PostMapping
    public Result<Void> submit(@RequestBody Map<String, String> body) {
        SysUser user = getCurrentUser();
        approvalService.submit(user.getId(), body.get("title"), body.get("content"));
        return Result.ok("申请提交成功");
    }

    @GetMapping("/my")
    public Result<Object> listMine(@RequestParam(defaultValue = "1") int pageNum,
                                   @RequestParam(defaultValue = "10") int pageSize) {
        SysUser user = getCurrentUser();
        return Result.ok(approvalService.listMine(pageNum, pageSize, user.getId()));
    }

    @GetMapping("/{id}/logs")
    public Result<Object> logs(@PathVariable Long id) {
        return Result.ok(approvalService.listLogs(id));
    }

    @GetMapping
    public Result<Object> listAll(@RequestParam(defaultValue = "1") int pageNum,
                                  @RequestParam(defaultValue = "10") int pageSize,
                                  @RequestParam(required = false) Integer status) {
        return Result.ok(approvalService.listAll(pageNum, pageSize, status));
    }

    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        SysUser user = getCurrentUser();
        approvalService.approve(id, user.getId());
        return Result.ok("审批通过");
    }

    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id,
                               @RequestBody Map<String, String> body) {
        SysUser user = getCurrentUser();
        approvalService.reject(id, user.getId(), body.get("comment"));
        return Result.ok("已打回");
    }
}
