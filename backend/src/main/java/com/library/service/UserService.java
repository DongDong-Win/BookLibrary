package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.entity.User;

public interface UserService extends IService<User> {
    User login(String username, String password);

    void register(RegisterRequest request);

    IPage<User> getUsers(Integer page, Integer size, String role, Integer status, String keyword);

    void addUser(User user);

    void updateUser(User user);

    void changeStatus(Long id, Integer status);

    void resetPassword(Long id);

    void changePassword(Long userId, String oldPassword, String newPassword);
}
