package com.campus.im.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群聊成员实体类
 * <p>
 * 对应数据库 room_member 表，存储群聊房间的成员关系。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Data
public class RoomMember {

    /** 主键 */
    private Long id;

    /** 房间ID */
    private Long roomId;

    /** 用户ID */
    private Long userId;

    /** 角色：0成员 1管理员 2群主 */
    private Integer role;

    /** 加入时间 */
    private LocalDateTime createTime;
}
