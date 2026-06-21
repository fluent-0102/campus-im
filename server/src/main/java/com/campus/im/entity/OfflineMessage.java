package com.campus.im.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 离线消息实体类
 * <p>
 * 对应数据库 offline_message 表，存储用户离线时收到的消息。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@Data
public class OfflineMessage {

    /** 主键 */
    private Long id;

    /** 接收者ID */
    private Long userId;

    /** 原消息ID */
    private String msgId;

    /** 类型：0私聊 1群聊 */
    private Integer msgType;

    /** 发送者ID */
    private Long fromUserId;

    /** 消息内容 */
    private String content;

    /** 消息时间 */
    private LocalDateTime createTime;
}
