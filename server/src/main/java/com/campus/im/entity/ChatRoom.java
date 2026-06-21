package com.campus.im.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群聊房间实体类
 * <p>
 * 对应数据库 chat_room 表，存储群聊房间信息。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Data
public class ChatRoom {

    /** 房间ID */
    private Long id;

    /** 房间名称 */
    private String roomName;

    /** 创建者ID */
    private Long creatorId;

    /** 类型：0公共 1私有 */
    private Integer roomType;

    /** 最大成员数 */
    private Integer maxMembers;

    /** 创建时间 */
    private LocalDateTime createTime;
}
