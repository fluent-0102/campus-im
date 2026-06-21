package com.campus.im.controller;

import com.campus.im.protocol.Result;
import com.campus.im.service.FriendService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 好友接口 Controller
 * <p>
 * 提供好友添加、删除、备注修改、好友列表查询等 REST 接口。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/friend")
public class FriendController {

    @Resource
    private FriendService friendService;

    /**
     * 添加好友
     *
     * @param request {userId, friendId, remark}
     * @return {code, msg}
     */
    @PostMapping("/add")
    public Result<Void> addFriend(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            Long friendId = Long.parseLong(request.get("friendId").toString());
            String remark = request.get("remark") != null ? request.get("remark").toString() : null;
            friendService.addFriend(userId, friendId, remark);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除好友
     *
     * @param request {userId, friendId}
     * @return {code, msg}
     */
    @PostMapping("/delete")
    public Result<Void> deleteFriend(@RequestBody Map<String, Object> request) {
        Long userId = Long.parseLong(request.get("userId").toString());
        Long friendId = Long.parseLong(request.get("friendId").toString());
        friendService.deleteFriend(userId, friendId);
        return Result.success();
    }

    /**
     * 修改备注名
     *
     * @param request {userId, friendId, remark}
     * @return {code, msg}
     */
    @PutMapping("/remark")
    public Result<Void> updateRemark(@RequestBody Map<String, Object> request) {
        Long userId = Long.parseLong(request.get("userId").toString());
        Long friendId = Long.parseLong(request.get("friendId").toString());
        String remark = request.get("remark").toString();
        friendService.updateRemark(userId, friendId, remark);
        return Result.success();
    }

    /**
     * 获取好友列表
     *
     * @param userId 用户ID
     * @return {code, msg, data: [friendList]}
     */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getFriendList(@RequestParam Long userId) {
        return Result.success(friendService.getFriendList(userId));
    }
}
