package com.campus.im.service;

import com.campus.im.entity.User;

import java.util.List;
import java.util.Map;

/**
 * 用户服务接口
 * <p>
 * 定义用户相关的业务操作。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
public interface UserService {

    /**
     * 用户注册
     *
     * @param username 用户名
     * @param password 密码（明文）
     * @param nickname 昵称
     * @return 注册成功的用户ID
     */
    Long register(String username, String password, String nickname);

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码（明文）
     * @return 登录成功返回用户信息，失败返回 null
     */
    User login(String username, String password);

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户对象
     */
    User getUserInfo(Long userId);

    /**
     * 获取在线用户列表
     *
     * @return 在线用户列表
     */
    List<User> getOnlineUsers();

    /**
     * 根据ID列表批量查询用户
     *
     * @param ids 用户ID列表
     * @return 用户列表
     */
    List<User> findByIds(List<Long> ids);
}
