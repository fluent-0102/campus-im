package com.campus.im.mapper;

import com.campus.im.entity.ChatRoom;
import org.apache.ibatis.annotations.*;

/**
 * 群聊房间 Mapper 接口
 * <p>
 * 提供群聊房间表的数据库操作方法。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Mapper
public interface ChatRoomMapper {

    /**
     * 创建房间
     *
     * @param room 房间对象
     * @return 影响行数
     */
    @Insert("INSERT INTO chat_room(room_name, creator_id, room_type, max_members) " +
            "VALUES(#{roomName}, #{creatorId}, #{roomType}, #{maxMembers})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatRoom room);

    /**
     * 根据ID查询房间
     *
     * @param id 房间ID
     * @return 房间对象
     */
    @Select("SELECT * FROM chat_room WHERE id = #{id}")
    ChatRoom findById(Long id);

    /**
     * 查询所有公共房间
     *
     * @return 房间列表
     */
    @Select("SELECT * FROM chat_room WHERE room_type = 0")
    java.util.List<ChatRoom> findAllPublic();
}
