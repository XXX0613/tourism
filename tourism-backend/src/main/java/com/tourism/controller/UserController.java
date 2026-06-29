package com.tourism.controller;

import com.tourism.common.Result;
import com.tourism.dto.PasswordDTO;
import com.tourism.entity.User;
import com.tourism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/info")
    public Result<User> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        user.setPassword(null);
        return Result.ok(user);
    }

    @PutMapping("/info")
    public Result<?> updateInfo(@RequestBody User form, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = new User();
        user.setId(userId);
        user.setNickname(form.getNickname());
        user.setPhone(form.getPhone());
        user.setEmail(form.getEmail());
        user.setAvatar(form.getAvatar());
        userService.updateById(user);
        return Result.ok();
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@Valid @RequestBody PasswordDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.ok();
    }
}
