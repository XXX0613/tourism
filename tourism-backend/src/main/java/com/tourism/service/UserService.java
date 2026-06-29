package com.tourism.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tourism.entity.User;

public interface UserService extends IService<User> {
    String login(String username, String password);
    void register(String username, String password, String nickname);
    void updatePassword(Long userId, String oldPassword, String newPassword);
}
