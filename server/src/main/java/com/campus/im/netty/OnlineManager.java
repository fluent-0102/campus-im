package com.campus.im.netty;

import io.netty.channel.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 在线用户管理器
 * <p>
 * 维护用户ID与 Netty Channel 的映射关系，提供用户在线状态查询、
 * Channel 获取、在线用户列表等功能。
 * </p>
 * <p>
 * 负责人：刘晨阳
 * </p>
 *
 * @author 刘晨阳
 * @since 1.0.0
 */
@Component
public class OnlineManager {

    private static final Logger log = LoggerFactory.getLogger(OnlineManager.class);

    /** 用户ID -> Channel 映射 */
    private final Map<String, Channel> userChannels = new ConcurrentHashMap<>();

    /** Channel -> 用户ID 映射（反向查询） */
    private final Map<Channel, String> channelUsers = new ConcurrentHashMap<>();

    /**
     * 添加用户连接
     *
     * @param userId  用户ID
     * @param channel Netty Channel
     */
    public void addUser(String userId, Channel channel) {
        userChannels.put(userId, channel);
        channelUsers.put(channel, userId);
        log.info("用户上线: userId={}, 当前在线人数={}", userId, userChannels.size());
    }

    /**
     * 移除用户连接
     *
     * @param userId 用户ID
     */
    public void removeUser(String userId) {
        Channel channel = userChannels.remove(userId);
        if (channel != null) {
            channelUsers.remove(channel);
        }
        log.info("用户下线: userId={}, 当前在线人数={}", userId, userChannels.size());
    }

    /**
     * 通过 Channel 移除用户
     *
     * @param channel Netty Channel
     */
    public void removeByChannel(Channel channel) {
        String userId = channelUsers.remove(channel);
        if (userId != null) {
            userChannels.remove(userId);
        }
        log.info("用户断开: userId={}, 当前在线人数={}", userId, userChannels.size());
    }

    /**
     * 判断用户是否在线
     *
     * @param userId 用户ID
     * @return true 表示在线
     */
    public boolean isOnline(String userId) {
        return userChannels.containsKey(userId);
    }

    /**
     * 获取用户的 Channel
     *
     * @param userId 用户ID
     * @return Channel，不在线则返回 null
     */
    public Channel getChannel(String userId) {
        return userChannels.get(userId);
    }

    /**
     * 获取所有在线用户ID
     *
     * @return 用户ID列表
     */
    public List<Long> getOnlineUserIds() {
        List<Long> ids = new ArrayList<>();
        for (String id : userChannels.keySet()) {
            try {
                ids.add(Long.parseLong(id));
            } catch (NumberFormatException ignored) {
            }
        }
        return ids;
    }

    /**
     * 获取在线用户ID（字符串格式）
     *
     * @return 用户ID字符串集合
     */
    public Set<String> getOnlineUserIdSet() {
        return new HashSet<>(userChannels.keySet());
    }

    /**
     * 获取在线人数
     *
     * @return 在线人数
     */
    public int getOnlineCount() {
        return userChannels.size();
    }

    /**
     * 获取所有在线用户的 Channel 集合
     *
     * @return Channel 集合
     */
    public List<Channel> getAllChannels() {
        return new ArrayList<>(userChannels.values());
    }

    /**
     * 根据 Channel 获取用户ID
     *
     * @param channel Channel
     * @return 用户ID，不存在则返回 null
     */
    public String getUserIdByChannel(Channel channel) {
        return channelUsers.get(channel);
    }
}
