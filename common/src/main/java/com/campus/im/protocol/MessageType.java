package com.campus.im.protocol;

/**
 * 消息类型枚举
 * <p>
 * 定义系统中所有 WebSocket 通信的消息类型，用于消息路由分发。
 * </p>
 * <p>
 * 负责人：刘晨阳
 * </p>
 *
 * @author 刘晨阳
 * @since 1.0.0
 */
public enum MessageType {

    /**
     * 登录消息
     */
    LOGIN,

    /**
     * 登出消息
     */
    LOGOUT,

    /**
     * 私聊消息
     */
    PRIVATE,

    /**
     * 群聊消息
     */
    GROUP,

    /**
     * 文件消息
     */
    FILE,

    /**
     * 在线用户列表
     */
    ONLINE_USERS,

    /**
     * 用户上线通知
     */
    USER_ONLINE,

    /**
     * 用户下线通知
     */
    USER_OFFLINE,

    /**
     * 离线消息推送
     */
    OFFLINE_MSG,

    /**
     * 消息确认
     */
    ACK,

    /**
     * 心跳
     */
    HEARTBEAT;

    /**
     * 根据字符串获取枚举值，忽略大小写
     *
     * @param type 类型字符串
     * @return 枚举值，不存在则返回 null
     */
    public static MessageType fromString(String type) {
        if (type == null || type.trim().isEmpty()) {
            return null;
        }
        try {
            return MessageType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
