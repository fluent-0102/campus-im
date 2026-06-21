package com.campus.im.service;

import com.campus.im.entity.Message;

import java.util.List;
import java.util.Map;

/**
 * 消息服务接口
 * <p>
 * 定义消息存储和历史查询相关的业务操作。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
public interface MessageService {

    /**
     * 保存消息记录
     *
     * @param message 消息对象
     */
    void saveMessage(Message message);

    /**
     * 查询私聊历史消息
     *
     * @param userId   用户ID
     * @param targetId 对方ID
     * @param page     页码
     * @param size     每页条数
     * @return 消息列表
     */
    Map<String, Object> getPrivateHistory(Long userId, Long targetId, int page, int size);

    /**
     * 查询群聊历史消息
     *
     * @param roomId 房间ID
     * @param page    页码
     * @param size    每页条数
     * @return 消息列表
     */
    Map<String, Object> getGroupHistory(Long roomId, int page, int size);
}
