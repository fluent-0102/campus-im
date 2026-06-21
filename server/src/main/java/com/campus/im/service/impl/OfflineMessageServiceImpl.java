package com.campus.im.service.impl;

import com.campus.im.entity.OfflineMessage;
import com.campus.im.mapper.OfflineMessageMapper;
import com.campus.im.service.OfflineMessageService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 离线消息服务实现类
 * <p>
 * 实现离线消息存储、查询、删除等业务逻辑。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@Service
public class OfflineMessageServiceImpl implements OfflineMessageService {

    @Resource
    private OfflineMessageMapper offlineMessageMapper;

    @Override
    public void saveOfflineMessage(OfflineMessage message) {
        offlineMessageMapper.insert(message);
    }

    @Override
    public List<OfflineMessage> getOfflineMessages(Long userId) {
        return offlineMessageMapper.findByUserId(userId);
    }

    @Override
    public void deleteOfflineMessages(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        offlineMessageMapper.batchDelete(ids);
    }

    @Override
    public int countOfflineMessages(Long userId) {
        return offlineMessageMapper.countByUserId(userId);
    }
}
