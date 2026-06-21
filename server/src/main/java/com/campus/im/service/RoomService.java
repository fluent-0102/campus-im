package com.campus.im.service;

import com.campus.im.entity.ChatRoom;

import java.util.List;
import java.util.Map;

/**
 * 群聊房间服务接口
 * <p>
 * 定义群聊房间管理相关的业务操作。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
public interface RoomService {

    /**
     * 创建房间
     *
     * @param creatorId 创建者ID
     * @param roomName  房间名称
     * @return 房间ID
     */
    Long createRoom(Long creatorId, String roomName);

    /**
     * 加入房间
     *
     * @param userId 用户ID
     * @param roomId 房间ID
     */
    void joinRoom(Long userId, Long roomId);

    /**
     * 退出房间
     *
     * @param userId 用户ID
     * @param roomId 房间ID
     */
    void leaveRoom(Long userId, Long roomId);

    /**
     * 获取用户加入的房间列表
     *
     * @param userId 用户ID
     * @return 房间列表
     */
    List<Map<String, Object>> getRoomList(Long userId);

    /**
     * 获取房间成员列表
     *
     * @param roomId 房间ID
     * @return 成员列表
     */
    List<Map<String, Object>> getRoomMembers(Long roomId);

    /**
     * 获取房间成员ID列表
     *
     * @param roomId 房间ID
     * @return 成员ID列表
     */
    List<Long> getRoomMemberIds(Long roomId);
}
