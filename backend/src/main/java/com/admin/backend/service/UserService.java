package com.admin.backend.service;

import com.admin.backend.entity.SysUser;
import com.admin.backend.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private SysUserMapper userMapper;

    // 分页查询所有用户
    // Page 是 MyBatis-Plus 的分页对象，传入页码和每页条数
    public Page<SysUser> listUsers(int pageNum, int pageSize) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        return userMapper.selectPage(page, null);
    }

    // 更新用户状态：1=启用，0=禁用
    public void updateStatus(Long id, Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        userMapper.updateById(user);
    }
}
