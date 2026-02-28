package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.entity.User;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    //分页查询用户 (管理员)
    @GetMapping
    public Result<IPage<User>> list(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer size,
                                    @RequestParam(required = false) String role,
                                    @RequestParam(required = false) Integer status,
                                    @RequestParam(required = false) String keyword) {
        return Result.success(userService.getUsers(page, size, role, status, keyword));
    }

    @PostMapping
    public Result<String> add(@RequestBody User user) {
        userService.addUser(user);
        return Result.success("添加成功");
    }

    @PutMapping
    public Result<String> update(@RequestBody User user) {
        Long userId = (Long) org.springframework.security.core.context.SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getDetails();

        // 设置用户 ID
        user.setId(userId);

        userService.updateUser(user);
        return Result.success("修改成功");
    }

    @PutMapping("/{id}/status")
    public Result<String> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.changeStatus(id, status);
        return Result.success("状态更新成功");
    }

    @PutMapping("/{id}/reset-password")
    public Result<String> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("密码已重置为123456");
    }

    @PutMapping("/password")
    public Result<String> changePassword(@RequestBody Map<String, String> request) {
        // 从 JWT token 中获取用户 ID
        Long userId = (Long) org.springframework.security.core.context.SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getDetails();

        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        String confirmPassword = request.get("confirmPassword");

        // 验证新密码和确认密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            return Result.error("两次输入的密码不一致");
        }

        // 验证密码长度
        if (newPassword.length() < 6 || newPassword.length() > 20) {
            return Result.error("密码长度需为6-20个字符");
        }

        userService.changePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功");
    }
}
