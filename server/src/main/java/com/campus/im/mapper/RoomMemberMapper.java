package com.campus.im.mapper;

import com.campus.im.entity.RoomMember;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 群聊成员 Mapper 接口
 * <p>
 * 提供群聊成员表的数据库操作方法。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Mapper
public interface RoomMemberMapper {

    /**
     * 加入房间
     *
     * @param member 成员关系对象
     * @return 影响行数
     */
    @Insert("INSERT INTO room_member(room_id, user_id, role) VALUES(#{roomId}, #{userId}, #{role})")
    int insert(RoomMember member);

    /**
     * 退出房间
     *
     * @param roomId 房间ID
     * @param userId 用户ID
     * @return 影响行数
     */
    @Delete("DELETE FROM room_member WHERE room_id = #{roomId} AND user_id = #{userId}")
    int delete(Long roomId, Long userId);

    /**
     * 查询房间成员列表
     *
     * @param roomId 房间ID
     * @return 成员列表
     */
    @Select("SELECT * FROM room_member WHERE room_id = #{roomId}")
    List<RoomMember> findByRoomId(Long roomId);

    /**
     * 查询用户加入的房间
     *
     * @param userId 用户ID
     * @return 成员关系列表
     */
    @Select("SELECT * FROM room_member WHERE user_id = #{userId}")
    List<RoomMember> findByUserId(Long userId);

    /**
     * 查询房间成员ID列表
     *
     * @param roomId 房间ID
     * @return 用户ID列表
     */
    @Select("SELECT user_id FROM room_member WHERE room_id = #{roomId}")
    List<Long> findMemberIdsByRoomId(Long roomId);
}
