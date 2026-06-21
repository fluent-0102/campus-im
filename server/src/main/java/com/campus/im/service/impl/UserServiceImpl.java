package com.campus.im.service.impl;

import com.campus.im.entity.User;
import com.campus.im.mapper.UserMapper;
import com.campus.im.netty.OnlineManager;
import com.campus.im.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户服务实现类
 * <p>
 * 实现用户注册、登录、信息查询等业务逻辑。
 * 密码使用 BCrypt 加密存储。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private BCryptPasswordEncoder passwordEncoder;

    @Resource
    private OnlineManager onlineManager;

    @Override
    public Long register(String username, String password, String nickname) {
        // 检查用户名是否已存在
        User existUser = userMapper.findByUsername(username);
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setStatus(0);

        userMapper.insert(user);
        return user.getId();
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() == 1) {
            throw new RuntimeException("账号已被禁用");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 清除密码后返回
        user.setPassword(null);
        return user;
    }

    @Override
    public User getUserInfo(Long userId) {
        User user = userMapper.findById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public List<User> getOnlineUsers() {
        List<Long> onlineUserIds = onlineManager.getOnlineUserIds();
        if (onlineUserIds.isEmpty()) {
            return List.of();
        }
        List<User> users = userMapper.findByIds(onlineUserIds);
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    @Override
    public List<User> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<User> users = userMapper.findByIds(ids);
        users.forEach(u -> u.setPassword(null));
        return users;
    }
}
