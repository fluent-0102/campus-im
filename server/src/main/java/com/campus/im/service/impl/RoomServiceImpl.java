package com.campus.im.service.impl;

import com.campus.im.entity.ChatRoom;
import com.campus.im.entity.RoomMember;
import com.campus.im.entity.User;
import com.campus.im.mapper.ChatRoomMapper;
import com.campus.im.mapper.RoomMemberMapper;
import com.campus.im.mapper.UserMapper;
import com.campus.im.service.RoomService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 群聊房间服务实现类
 * <p>
 * 实现房间创建、加入、退出、成员查询等业务逻辑。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Service
public class RoomServiceImpl implements RoomService {

    @Resource
    private ChatRoomMapper chatRoomMapper;

    @Resource
    private RoomMemberMapper roomMemberMapper;

    @Resource
    private UserMapper userMapper;

    @Override
    public Long createRoom(Long creatorId, String roomName) {
        ChatRoom room = new ChatRoom();
        room.setRoomName(roomName);
        room.setCreatorId(creatorId);
        room.setRoomType(0);
        room.setMaxMembers(200);
        chatRoomMapper.insert(room);

        // 创建者自动加入房间，角色为群主
        RoomMember member = new RoomMember();
        member.setRoomId(room.getId());
        member.setUserId(creatorId);
        member.setRole(2);
        roomMemberMapper.insert(member);

        return room.getId();
    }

    @Override
    public void joinRoom(Long userId, Long roomId) {
        ChatRoom room = chatRoomMapper.findById(roomId);
        if (room == null) {
            throw new RuntimeException("房间不存在");
        }
        // 检查是否已加入
        List<RoomMember> members = roomMemberMapper.findByUserId(userId);
        boolean alreadyJoined = members.stream().anyMatch(m -> m.getRoomId().equals(roomId));
        if (alreadyJoined) {
            throw new RuntimeException("已加入该房间");
        }
        RoomMember member = new RoomMember();
        member.setRoomId(roomId);
        member.setUserId(userId);
        member.setRole(0);
        roomMemberMapper.insert(member);
    }

    @Override
    public void leaveRoom(Long userId, Long roomId) {
        roomMemberMapper.delete(roomId, userId);
    }

    @Override
    public List<Map<String, Object>> getRoomList(Long userId) {
        List<RoomMember> members = roomMemberMapper.findByUserId(userId);
        if (members.isEmpty()) {
            return List.of();
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (RoomMember m : members) {
            ChatRoom room = chatRoomMapper.findById(m.getRoomId());
            if (room == null) continue;
            List<RoomMember> roomMembers = roomMemberMapper.findByRoomId(room.getId());
            Map<String, Object> item = new HashMap<>();
            item.put("roomId", room.getId());
            item.put("roomName", room.getRoomName());
            item.put("memberCount", roomMembers.size());
            item.put("role", m.getRole());
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getRoomMembers(Long roomId) {
        List<RoomMember> members = roomMemberMapper.findByRoomId(roomId);
        if (members.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = members.stream().map(RoomMember::getUserId).toList();
        List<User> users = userMapper.findByIds(userIds);

        Map<Long, User> userMap = new HashMap<>();
        users.forEach(u -> userMap.put(u.getId(), u));

        List<Map<String, Object>> result = new ArrayList<>();
        for (RoomMember m : members) {
            User u = userMap.get(m.getUserId());
            if (u == null) continue;
            Map<String, Object> item = new HashMap<>();
            item.put("userId", u.getId());
            item.put("nickname", u.getNickname());
            item.put("role", m.getRole());
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Long> getRoomMemberIds(Long roomId) {
        return roomMemberMapper.findMemberIdsByRoomId(roomId);
    }
}
