package com.campus.im.service.impl;

import com.campus.im.entity.Friend;
import com.campus.im.entity.User;
import com.campus.im.mapper.FriendMapper;
import com.campus.im.mapper.UserMapper;
import com.campus.im.netty.OnlineManager;
import com.campus.im.service.FriendService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 好友服务实现类
 * <p>
 * 实现好友添加、删除、备注修改、列表查询等业务逻辑。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Service
public class FriendServiceImpl implements FriendService {

    @Resource
    private FriendMapper friendMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private OnlineManager onlineManager;

    @Override
    public void addFriend(Long userId, Long friendId, String remark) {
        if (userId.equals(friendId)) {
            throw new RuntimeException("不能添加自己为好友");
        }
        User friend = userMapper.findById(friendId);
        if (friend == null) {
            throw new RuntimeException("目标用户不存在");
        }
        // 检查是否已是好友
        Friend exist = friendMapper.findFriend(userId, friendId);
        if (exist != null) {
            throw new RuntimeException("已经是好友了");
        }
        // 添加好友关系（双向）
        Friend f1 = new Friend();
        f1.setUserId(userId);
        f1.setFriendId(friendId);
        f1.setRemark(remark);
        f1.setStatus(1);
        friendMapper.insert(f1);

        Friend f2 = new Friend();
        f2.setUserId(friendId);
        f2.setFriendId(userId);
        f2.setRemark(null);
        f2.setStatus(1);
        friendMapper.insert(f2);
    }

    @Override
    public void deleteFriend(Long userId, Long friendId) {
        friendMapper.delete(userId, friendId);
        friendMapper.delete(friendId, userId);
    }

    @Override
    public void updateRemark(Long userId, Long friendId, String remark) {
        friendMapper.updateRemark(userId, friendId, remark);
    }

    @Override
    public List<Map<String, Object>> getFriendList(Long userId) {
        List<Friend> friends = friendMapper.findFriendList(userId);
        if (friends.isEmpty()) {
            return List.of();
        }
        List<Long> friendIds = friends.stream().map(Friend::getFriendId).toList();
        List<User> users = userMapper.findByIds(friendIds);

        Map<Long, User> userMap = new HashMap<>();
        users.forEach(u -> userMap.put(u.getId(), u));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Friend f : friends) {
            User u = userMap.get(f.getFriendId());
            if (u == null) continue;
            Map<String, Object> item = new HashMap<>();
            item.put("friendId", u.getId());
            item.put("nickname", u.getNickname());
            item.put("avatar", u.getAvatar());
            item.put("remark", f.getRemark());
            item.put("online", onlineManager.isOnline(String.valueOf(u.getId())));
            result.add(item);
        }
        return result;
    }
}
