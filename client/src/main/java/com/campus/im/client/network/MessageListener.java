package com.campus.im.client.network;

import com.campus.im.protocol.Message;

/**
 * 消息监听器接口
 * <p>
 * 定义客户端接收消息的回调方法，由 UI 控制器实现。
 * 当网络层收到消息时，通过此接口通知 UI 层更新界面。
 * </p>
 * <p>
 * 负责人：李懿澔
 * </p>
 *
 * @author 李懿澔
 * @since 1.0.0
 */
public interface MessageListener {

    /**
     * 收到私聊消息
     *
     * @param message 消息对象
     */
    void onPrivateMessage(Message message);

    /**
     * 收到群聊消息
     *
     * @param message 消息对象
     */
    void onGroupMessage(Message message);

    /**
     * 收到文件消息通知
     *
     * @param message 消息对象
     */
    void onFileMessage(Message message);

    /**
     * 用户上线通知
     *
     * @param userId 用户ID
     */
    void onUserOnline(String userId);

    /**
     * 用户下线通知
     *
     * @param userId 用户ID
     */
    void onUserOffline(String userId);

    /**
     * 收到消息确认（ACK）
     *
     * @param msgId 原消息ID
     */
    void onAck(String msgId);

    /**
     * 收到离线消息
     *
     * @param message 消息对象
     */
    void onOfflineMessage(Message message);

    /**
     * 收到在线用户列表
     *
     * @param content 用户列表JSON
     */
    void onOnlineUsers(String content);
}
