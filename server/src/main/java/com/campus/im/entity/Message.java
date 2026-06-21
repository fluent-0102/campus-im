package com.campus.im.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息记录实体类
 * <p>
 * 对应数据库 message 表，存储所有聊天消息记录。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Data
public class Message {

    /** 消息ID（自增） */
    private Long id;

    /** 客户端生成的唯一ID */
    private String msgId;

    /** 类型：0私聊 1群聊 */
    private Integer msgType;

    /** 发送者ID */
    private Long fromUserId;

    /** 接收者ID（私聊） */
    private Long toUserId;

    /** 房间ID（群聊） */
    private Long toRoomId;

    /** 内容类型：0文本 1文件 2图片 */
    private Integer contentType;

    /** 消息内容 */
    private String content;

    /** 发送时间 */
    private LocalDateTime createTime;
}
