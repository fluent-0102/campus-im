package com.campus.im.client.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天消息数据模型
 * <p>
 * 客户端用于展示聊天消息的模型类，支持私聊和群聊消息。
 * </p>
 * <p>
 * 负责人：李懿澔
 * </p>
 *
 * @author 李懿澔
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    /** 消息ID */
    private String msgId;

    /** 消息类型：PRIVATE私聊 GROUP群聊 */
    private String type;

    /** 发送者ID */
    private Long fromUserId;

    /** 发送者昵称（用于显示） */
    private String fromNickname;

    /** 接收者ID（私聊为用户ID，群聊为房间ID） */
    private Long toId;

    /** 消息内容 */
    private String content;

    /** 时间戳 */
    private long timestamp;

    /** 是否为自己发送的消息 */
    private boolean isMine;

    /** 消息时间（格式化显示） */
    private String timeStr;

    /**
     * 创建接收的消息
     *
     * @param msgId     消息ID
     * @param type      类型
     * @param fromUserId 发送者
     * @param content   内容
     * @param timestamp 时间戳
     * @return ChatMessage
     */
    public static ChatMessage received(String msgId, String type, Long fromUserId, String content, long timestamp) {
        return ChatMessage.builder()
                .msgId(msgId)
                .type(type)
                .fromUserId(fromUserId)
                .content(content)
                .timestamp(timestamp)
                .isMine(false)
                .build();
    }

    /**
     * 创建发送的消息
     *
     * @param msgId     消息ID
     * @param type      类型
     * @param toId      接收者
     * @param content   内容
     * @param timestamp 时间戳
     * @return ChatMessage
     */
    public static ChatMessage sent(String msgId, String type, Long toId, String content, long timestamp) {
        return ChatMessage.builder()
                .msgId(msgId)
                .type(type)
                .toId(toId)
                .content(content)
                .timestamp(timestamp)
                .isMine(true)
                .build();
    }
}
