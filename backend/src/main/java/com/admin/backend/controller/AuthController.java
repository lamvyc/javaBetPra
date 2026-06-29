package com.admin.backend.controller;

import com.admin.backend.dto.LoginDTO;
import com.admin.backend.dto.RegisterDTO;
import com.admin.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

// @RestController = @Controller + @ResponseBody
// 意思是：这是一个接口控制器，方法返回值直接作为 JSON 响应
@RestController
@RequestMapping("/api/auth")   // 这个 Controller 下所有接口都以 /api/auth 开头
public class AuthController {

    @Autowired
    private AuthService authService;

    // POST /api/auth/register
    // @RequestBody 表示从请求体里读取 JSON 数据，映射到 RegisterDTO
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterDTO dto) {
        authService.register(dto);
        Map<String, Object> result = new HashMap<>();
        result.put("message", "注册成功");
        return result;
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginDTO dto) {
        String token = authService.login(dto);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("message", "登录成功");
        return result;
    }
}
