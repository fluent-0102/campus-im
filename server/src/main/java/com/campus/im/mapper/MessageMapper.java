package com.campus.im.mapper;

import com.campus.im.entity.Message;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 消息记录 Mapper 接口
 * <p>
 * 提供消息记录表的数据库操作方法。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Mapper
public interface MessageMapper {

    /**
     * 插入消息记录
     *
     * @param message 消息对象
     * @return 影响行数
     */
    @Insert("INSERT INTO message(msg_id, msg_type, from_user_id, to_user_id, to_room_id, content_type, content) " +
            "VALUES(#{msgId}, #{msgType}, #{fromUserId}, #{toUserId}, #{toRoomId}, #{contentType}, #{content})")
    int insert(Message message);

    /**
     * 查询私聊历史消息（分页）
     *
     * @param fromUserId 发送者ID
     * @param toUserId   接收者ID
     * @param offset     偏移量
     * @param size       每页条数
     * @return 消息列表
     */
    @Select("SELECT * FROM message WHERE msg_type = 0 AND " +
            "((from_user_id = #{fromUserId} AND to_user_id = #{toUserId}) " +
            "OR (from_user_id = #{toUserId} AND to_user_id = #{fromUserId})) " +
            "ORDER BY create_time ASC LIMIT #{offset}, #{size}")
    List<Message> findPrivateHistory(@Param("fromUserId") Long fromUserId,
                                     @Param("toUserId") Long toUserId,
                                     @Param("offset") int offset,
                                     @Param("size") int size);

    /**
     * 查询私聊历史消息总数
     *
     * @param fromUserId 发送者ID
     * @param toUserId   接收者ID
     * @return 总数
     */
    @Select("SELECT COUNT(*) FROM message WHERE msg_type = 0 AND " +
            "((from_user_id = #{fromUserId} AND to_user_id = #{toUserId}) " +
            "OR (from_user_id = #{toUserId} AND to_user_id = #{fromUserId}))")
    int countPrivateHistory(@Param("fromUserId") Long fromUserId, @Param("toUserId") Long toUserId);

    /**
     * 查询群聊历史消息（分页）
     *
     * @param roomId 房间ID
     * @param offset 偏移量
     * @param size   每页条数
     * @return 消息列表
     */
    @Select("SELECT * FROM message WHERE msg_type = 1 AND to_room_id = #{roomId} " +
            "ORDER BY create_time ASC LIMIT #{offset}, #{size}")
    List<Message> findGroupHistory(@Param("roomId") Long roomId,
                                   @Param("offset") int offset,
                                   @Param("size") int size);

    /**
     * 查询群聊历史消息总数
     *
     * @param roomId 房间ID
     * @return 总数
     */
    @Select("SELECT COUNT(*) FROM message WHERE msg_type = 1 AND to_room_id = #{roomId}")
    int countGroupHistory(Long roomId);
}
