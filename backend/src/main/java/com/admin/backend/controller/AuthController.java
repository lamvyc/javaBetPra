package com.admin.backend.controller;

import com.admin.backend.common.Result;
import com.admin.backend.dto.ChangePasswordDTO;
import com.admin.backend.dto.LoginDTO;
import com.admin.backend.dto.RegisterDTO;
import com.admin.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    // @Valid：触发 DTO 上的校验注解；校验失败会抛 MethodArgumentNotValidException
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.ok("注册成功");
    }

    @PostMapping("/login")
    public Result<Map<String, String>> login(@Valid @RequestBody LoginDTO dto) {
        String token = authService.login(dto);
        return Result.ok(Map.of("token", token));
    }

    // PUT /api/auth/password  修改当前登录用户的密码
    // 需要登录才能访问（SecurityConfig 里 /api/auth/password 不在 permitAll 范围内）
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        // 从 Spring Security 上下文里取当前用户名（JwtAuthFilter 已经解析 token 放进去了）
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        authService.changePassword(username, dto);
        return Result.ok("密码修改成功");
    }
}
