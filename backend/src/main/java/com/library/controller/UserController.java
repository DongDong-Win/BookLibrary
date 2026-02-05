package com.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.Result;
import com.library.entity.User;
import com.library.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;

    @GetMapping
    public Result<IPage<User>> list(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer size,
                                    @RequestParam(required = false) String role,
                                    @RequestParam(required = false) Integer status,
                                    @RequestParam(required = false) String keyword) {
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
        
        return Result.success(userMapper.selectPage(new Page<>(page, size), queryWrapper));
    }

    @PostMapping
    public Result<String> add(@RequestBody User user) {
        userMapper.insert(user);
        return Result.success("添加成功");
    }

    @PutMapping
    public Result<String> update(@RequestBody User user) {
        userMapper.updateById(user);
        return Result.success("修改成功");
    }

    @PutMapping("/{id}/status")
    public Result<String> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        userMapper.updateById(user);
        return Result.success("状态更新成功");
    }

    @PutMapping("/{id}/reset-password")
    public Result<String> resetPassword(@PathVariable Long id) {
        User user = new User();
        user.setId(id);
        user.setPassword("123456");
        userMapper.updateById(user);
        return Result.success("密码已重置为123456");
    }
}
