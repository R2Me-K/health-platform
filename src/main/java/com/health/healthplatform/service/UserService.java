package com.health.healthplatform.service;

import com.health.healthplatform.entity.User;
import com.health.healthplatform.mapper.UserMapper;
import com.health.healthplatform.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    public User register(User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>()
                .eq("username", user.getUsername())
        );
        if (existingUser != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        // 加密密码
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(PasswordUtil.encode(user.getPassword()));
        }
        
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
        // 清除密码返回
        user.setPassword(null);
        return user;
    }
    
    public User login(String username, String password) {
        User user = userMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>()
                .eq("username", username)
        );
        
        if (user == null) {
            return null;
        }
        
        // 验证密码
        if (user.getPassword() != null && PasswordUtil.matches(password, user.getPassword())) {
            // 清除密码返回
            user.setPassword(null);
            return user;
        }
        
        return null;
    }
    
    public User getUserById(Integer userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
    
    public void updateUser(User user) {
        // 如果更新了密码，需要加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(PasswordUtil.encode(user.getPassword()));
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
}

