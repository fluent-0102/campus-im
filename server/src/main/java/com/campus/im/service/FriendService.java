package com.campus.im.service;

import com.campus.im.entity.Friend;
import com.campus.im.entity.User;

import java.util.List;
import java.util.Map;

/**
 * 好友服务接口
 * <p>
 * 定义好友管理相关的业务操作。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
public interface FriendService {

    /**
     * 添加好友
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     * @param remark   备注名
     */
    void addFriend(Long userId, Long friendId, String remark);

    /**
     * 删除好友
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     */
    void deleteFriend(Long userId, Long friendId);

    /**
     * 修改备注名
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     * @param remark   备注名
     */
    void updateRemark(Long userId, Long friendId, String remark);

    /**
     * 获取好友列表（含在线状态）
     *
     * @param userId 用户ID
     * @return 好友信息列表
     */
    List<Map<String, Object>> getFriendList(Long userId);
}
