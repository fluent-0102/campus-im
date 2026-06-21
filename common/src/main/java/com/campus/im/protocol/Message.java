package com.campus.im.protocol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

/**
 * 消息协议类 - 所有 WebSocket 通信的基础消息格式
 * <p>
 * 该类定义了客户端与服务器之间、客户端与客户端之间通信的统一消息格式。
 * 所有消息（私聊、群聊、文件通知、系统通知等）都通过此类封装传输。
 * </p>
 * <p>
 * 负责人：刘晨阳
 * </p>
 *
 * @author 刘晨阳
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息类型（对应 MessageType 枚举）
     */
    private String type;

    /**
     * 发送者ID
     */
    private String from;

    /**
     * 接收者ID（私聊为用户ID，群聊为房间ID，系统消息为 "server" 或 "all"）
     */
    private String to;

    /**
     * 消息内容（文本内容或 JSON 格式的附加数据）
     */
    private String content;

    /**
     * 时间戳（毫秒）
     */
    private long timestamp;

    /**
     * 唯一消息ID（UUID，用于消息确认和去重）
     */
    private String msgId;

    /**
     * 快速创建消息的工厂方法
     *
     * @param type    消息类型
     * @param from    发送者
     * @param to      接收者
     * @param content 内容
     * @return 消息对象
     */
    public static Message of(String type, String from, String to, String content) {
        return Message.builder()
                .type(type)
                .from(from)
                .to(to)
                .content(content)
                .timestamp(System.currentTimeMillis())
                .msgId(UUID.randomUUID().toString().replace("-", ""))
                .build();
    }

    /**
     * 快速创建消息的工厂方法（指定消息ID）
     *
     * @param type    消息类型
     * @param from    发送者
     * @param to      接收者
     * @param content 内容
     * @param msgId   消息ID
     * @return 消息对象
     */
    public static Message of(String type, String from, String to, String content, String msgId) {
        return Message.builder()
                .type(type)
                .from(from)
                .to(to)
                .content(content)
                .timestamp(System.currentTimeMillis())
                .msgId(msgId)
                .build();
    }

    /**
     * 创建 ACK 确认消息
     *
     * @param to    接收者
     * @param msgId 原消息ID
     * @return ACK 消息
     */
    public static Message ack(String to, String msgId) {
        return Message.builder()
                .type(MessageType.ACK.name())
                .from("server")
                .to(to)
                .content(msgId)
                .timestamp(System.currentTimeMillis())
                .msgId(UUID.randomUUID().toString().replace("-", ""))
                .build();
    }

    /**
     * 创建心跳消息
     *
     * @param from 发送者
     * @return 心跳消息
     */
    public static Message heartbeat(String from) {
        return Message.builder()
                .type(MessageType.HEARTBEAT.name())
                .from(from)
                .to("server")
                .content("ping")
                .timestamp(System.currentTimeMillis())
                .msgId(UUID.randomUUID().toString().replace("-", ""))
                .build();
    }
}
