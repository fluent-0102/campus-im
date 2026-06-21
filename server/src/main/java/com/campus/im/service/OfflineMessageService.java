package com.campus.im.service;

import com.campus.im.entity.OfflineMessage;

import java.util.List;

/**
 * 离线消息服务接口
 * <p>
 * 定义离线消息存储和推送相关的业务操作。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
public interface OfflineMessageService {

    /**
     * 保存离线消息
     *
     * @param message 离线消息
     */
    void saveOfflineMessage(OfflineMessage message);

    /**
     * 获取用户的离线消息
     *
     * @param userId 用户ID
     * @return 离线消息列表
     */
    List<OfflineMessage> getOfflineMessages(Long userId);

    /**
     * 删除已推送的离线消息
     *
     * @param ids 离线消息ID列表
     */
    void deleteOfflineMessages(List<Long> ids);

    /**
     * 统计用户离线消息数量
     *
     * @param userId 用户ID
     * @return 数量
     */
    int countOfflineMessages(Long userId);
}
