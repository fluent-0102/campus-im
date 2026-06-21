package com.campus.im.controller;

import com.campus.im.protocol.Result;
import com.campus.im.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 消息历史记录接口 Controller
 * <p>
 * 提供私聊和群聊历史消息的分页查询接口，支持按时间倒序或正序查询。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/message")
public class MessageController {

    private static final Logger log = LoggerFactory.getLogger(MessageController.class);

    @Resource
    private MessageService messageService;

    /**
     * 查询私聊历史消息（分页）
     *
     * @param userId   当前用户ID
     * @param targetId 对方用户ID
     * @param page     页码（从1开始）
     * @param size     每页条数（默认20）
     * @return 分页消息列表
     */
    @GetMapping("/history")
    public Result<Map<String, Object>> getPrivateHistory(
            @RequestParam Long userId,
            @RequestParam Long targetId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (userId == null || targetId == null) {
            return Result.error("用户ID不能为空");
        }
        if (page < 1) {
            page = 1;
        }
        if (size < 1 || size > 100) {
            size = 20;
        }
        try {
            Map<String, Object> result = messageService.getPrivateHistory(userId, targetId, page, size);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询私聊历史消息失败: userId={}, targetId={}", userId, targetId, e);
            return Result.error("查询历史消息失败");
        }
    }

    /**
     * 查询群聊历史消息（分页）
     *
     * @param roomId 房间ID
     * @param page   页码（从1开始）
     * @param size   每页条数（默认20）
     * @return 分页消息列表
     */
    @GetMapping("/groupHistory")
    public Result<Map<String, Object>> getGroupHistory(
            @RequestParam Long roomId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (roomId == null) {
            return Result.error("房间ID不能为空");
        }
        if (page < 1) {
            page = 1;
        }
        if (size < 1 || size > 100) {
            size = 20;
        }
        try {
            Map<String, Object> result = messageService.getGroupHistory(roomId, page, size);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询群聊历史消息失败: roomId={}", roomId, e);
            return Result.error("查询历史消息失败");
        }
    }
}
