package com.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.library.common.Result;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.entity.User;
import com.library.mapper.UserMapper;
import com.library.utils.JwtUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        User user = userMapper.selectOne(new QueryWrapper<User>().eq("username", request.getUsername()));

        if (user == null || !request.getPassword().equals(user.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }

        String token = jwtUtils.generateToken(user.getUsername(), user.getRole(), user.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("role", user.getRole());
        data.put("username", user.getUsername());

        return Result.success(data);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }

        if (request.getUsername().length() < 3 || request.getUsername().length() > 20) {
            return Result.error("用户名长度需为3-20个字符");
        }

        if (!Pattern.matches("^[a-zA-Z0-9_]+$", request.getUsername())) {
            return Result.error("用户名只能包含字母、数字、下划线");
        }

        if (request.getPassword() == null || request.getPassword().length() < 6 || request.getPassword().length() > 20) {
            return Result.error("密码长度需为6-20个字符");
        }

        if (request.getPhone() != null && !request.getPhone().isEmpty() && !Pattern.matches("^1[3-9]\\d{9}$", request.getPhone())) {
            return Result.error("请输入正确的手机号格式");
        }

        User existUser = userMapper.selectOne(new QueryWrapper<User>().eq("username", request.getUsername()));
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setPhone(request.getPhone());
        user.setRole("USER");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());

        userMapper.insert(user);

        return Result.success(null);
    }
}
