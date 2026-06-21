package com.campus.im.client.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 群聊房间数据模型
 * <p>
 * 客户端用于展示群聊房间信息的模型类。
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
public class RoomModel {

    /** 房间ID */
    private Long roomId;

    /** 房间名称 */
    private String roomName;

    /** 成员数量 */
    private Integer memberCount;

    /** 当前用户在房间中的角色：0普通成员 1管理员 2群主 */
    private Integer role;
}
