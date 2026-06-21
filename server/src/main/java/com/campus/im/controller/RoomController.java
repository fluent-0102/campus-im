package com.campus.im.controller;

import com.campus.im.protocol.Result;
import com.campus.im.service.RoomService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 群聊房间接口 Controller
 * <p>
 * 提供房间创建、加入、退出、列表查询等 REST 接口。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/room")
public class RoomController {

    @Resource
    private RoomService roomService;

    /**
     * 创建群聊房间
     *
     * @param request {creatorId, roomName}
     * @return {code, msg, data: roomId}
     */
    @PostMapping("/create")
    public Result<Long> createRoom(@RequestBody Map<String, Object> request) {
        Long creatorId = Long.parseLong(request.get("creatorId").toString());
        String roomName = request.get("roomName").toString();
        Long roomId = roomService.createRoom(creatorId, roomName);
        return Result.success("创建成功", roomId);
    }

    /**
     * 加入房间
     *
     * @param request {userId, roomId}
     * @return {code, msg}
     */
    @PostMapping("/join")
    public Result<Void> joinRoom(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            Long roomId = Long.parseLong(request.get("roomId").toString());
            roomService.joinRoom(userId, roomId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 退出房间
     *
     * @param request {userId, roomId}
     * @return {code, msg}
     */
    @PostMapping("/leave")
    public Result<Void> leaveRoom(@RequestBody Map<String, Object> request) {
        Long userId = Long.parseLong(request.get("userId").toString());
        Long roomId = Long.parseLong(request.get("roomId").toString());
        roomService.leaveRoom(userId, roomId);
        return Result.success();
    }

    /**
     * 获取房间列表
     *
     * @param userId 用户ID
     * @return {code, msg, data: [roomList]}
     */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getRoomList(@RequestParam Long userId) {
        return Result.success(roomService.getRoomList(userId));
    }

    /**
     * 获取房间成员
     *
     * @param roomId 房间ID
     * @return {code, msg, data: [memberList]}
     */
    @GetMapping("/members")
    public Result<List<Map<String, Object>>> getRoomMembers(@RequestParam Long roomId) {
        return Result.success(roomService.getRoomMembers(roomId));
    }
}
