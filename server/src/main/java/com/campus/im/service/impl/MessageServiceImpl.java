package com.campus.im.service.impl;

import com.campus.im.entity.Message;
import com.campus.im.mapper.MessageMapper;
import com.campus.im.service.MessageService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息服务实现类
 * <p>
 * 实现消息存储和历史查询等业务逻辑。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Service
public class MessageServiceImpl implements MessageService {

    @Resource
    private MessageMapper messageMapper;

    @Override
    public void saveMessage(Message message) {
        messageMapper.insert(message);
    }

    @Override
    public Map<String, Object> getPrivateHistory(Long userId, Long targetId, int page, int size) {
        int offset = (page - 1) * size;
        List<Message> messages = messageMapper.findPrivateHistory(userId, targetId, offset, size);
        int total = messageMapper.countPrivateHistory(userId, targetId);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("list", messages);
        return result;
    }

    @Override
    public Map<String, Object> getGroupHistory(Long roomId, int page, int size) {
        int offset = (page - 1) * size;
        List<Message> messages = messageMapper.findGroupHistory(roomId, offset, size);
        int total = messageMapper.countGroupHistory(roomId);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("list", messages);
        return result;
    }
}
