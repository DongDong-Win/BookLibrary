package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.entity.User;
import com.library.mapper.UserMapper;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;

    @Override
    public User login(String username, String password) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<User>().eq("username", username);
        User user = userMapper.selectOne(queryWrapper);
        
        if (user == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        
        if (!password.equals(user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        
        return user;
    }

    @Override
    public void register(RegisterRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        if (request.getUsername().length() < 3 || request.getUsername().length() > 20) {
            throw new IllegalArgumentException("用户名长度需为3-20个字符");
        }

        if (!Pattern.matches("^[a-zA-Z0-9_]+$", request.getUsername())) {
            throw new IllegalArgumentException("用户名只能包含字母、数字、下划线");
        }

        if (request.getPassword() == null || request.getPassword().length() < 6 || request.getPassword().length() > 20) {
            throw new IllegalArgumentException("密码长度需为6-20个字符");
        }

        if (request.getPhone() == null || request.getPhone().isEmpty()) {
            throw new IllegalArgumentException("手机号不能为空");
        }

        if (!Pattern.matches("^1[3-9]\\d{9}$", request.getPhone())) {
            throw new IllegalArgumentException("请输入正确的手机号格式");
        }

        if (request.getEmail() == null || request.getEmail().isEmpty()) {
            throw new IllegalArgumentException("邮箱不能为空");
        }

        if (!Pattern.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", request.getEmail())) {
            throw new IllegalArgumentException("请输入正确的邮箱格式");
        }

        User existUser = userMapper.selectOne(new QueryWrapper<User>().eq("username", request.getUsername()));
        if (existUser != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole("USER");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());

        userMapper.insert(user);
    }

    @Override
    public IPage<User> getUsers(Integer page, Integer size, String role, Integer status, String keyword) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<User>().orderByDesc("create_time");

        if (role != null && !role.isEmpty()) {
            queryWrapper.eq("role", role);
        }

        if (status != null) {
            queryWrapper.eq("status", status);
        }

        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like("username", keyword).or().like("phone", keyword).or().like("email", keyword);
        }

        return userMapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    @Override
    public void addUser(User user) {
        userMapper.insert(user);
    }

    @Override
    public void updateUser(User user) {
        userMapper.updateById(user);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public void resetPassword(Long id) {
        User user = new User();
        user.setId(id);
        user.setPassword("123456");
        userMapper.updateById(user);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 验证旧密码
        if (!oldPassword.equals(user.getPassword())) {
            throw new IllegalArgumentException("旧密码错误");
        }

        // 更新新密码
        user.setPassword(newPassword);
        userMapper.updateById(user);
    }
}
