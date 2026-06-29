package com.admin.backend.service;

import com.admin.backend.dto.LoginDTO;
import com.admin.backend.dto.RegisterDTO;
import com.admin.backend.dto.ChangePasswordDTO;
import com.admin.backend.entity.SysUser;
import com.admin.backend.mapper.SysUserMapper;
import com.admin.backend.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// @Service 标记这是业务逻辑层
// 规则：Controller 只接参数、返回结果；真正的业务逻辑写在 Service 里
@Service
public class AuthService {

    // @Autowired 让 Spring 自动注入，不用自己 new 对象
    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;  // Spring Security 提供的密码加密工具

    @Autowired
    private JwtUtil jwtUtil;

    public void register(RegisterDTO dto) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, dto.getUsername());
        if (userMapper.selectOne(wrapper) != null) {
            throw new RuntimeException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        // 密码必须加密存储，passwordEncoder.encode() 使用 BCrypt 算法
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setRole("user");
        userMapper.insert(user);
    }

    public String login(LoginDTO dto) {
        // 根据用户名查用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, dto.getUsername());
        SysUser user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 用户被禁用
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        // passwordEncoder.matches() 比对明文和加密后的密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 登录成功，生成 JWT token 返回给前端
        return jwtUtil.generateToken(user.getUsername());
    }

    // 修改密码：需要验证旧密码，再更新为新密码（BCrypt 加密存储）
    public void changePassword(String username, ChangePasswordDTO dto) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser user = userMapper.selectOne(wrapper);

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("旧密码不正确");
        }

        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(update);
    }
}
