package com.campus.im.controller;

import com.campus.im.entity.User;
import com.campus.im.protocol.Result;
import com.campus.im.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 用户接口 Controller
 * <p>
 * 提供用户注册、登录、信息查询、在线用户列表等 REST 接口。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 用户注册
     *
     * @param request {username, password, nickname}
     * @return {code, msg, data: userId}
     */
    @PostMapping("/register")
    public Result<Long> register(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String nickname = request.get("nickname");
        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error("密码不能为空");
        }
        if (nickname == null || nickname.trim().isEmpty()) {
            return Result.error("昵称不能为空");
        }
        try {
            Long userId = userService.register(username, password, nickname);
            return Result.success("注册成功", userId);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户登录
     *
     * @param request {username, password}
     * @return {code, msg, data: userInfo}
     */
    @PostMapping("/login")
    public Result<User> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        if (username == null || password == null) {
            return Result.error("用户名或密码不能为空");
        }
        try {
            User user = userService.login(username, password);
            return Result.success("登录成功", user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return {code, msg, data: userInfo}
     */
    @GetMapping("/info/{userId}")
    public Result<User> getUserInfo(@PathVariable Long userId) {
        User user = userService.getUserInfo(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 获取在线用户列表
     *
     * @return {code, msg, data: [userList]}
     */
    @GetMapping("/online")
    public Result<List<User>> getOnlineUsers() {
        return Result.success(userService.getOnlineUsers());
    }
}
