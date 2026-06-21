package com.campus.im.mapper;

import com.campus.im.entity.Friend;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 好友关系 Mapper 接口
 * <p>
 * 提供好友关系表的数据库操作方法。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Mapper
public interface FriendMapper {

    /**
     * 添加好友
     *
     * @param friend 好友关系对象
     * @return 影响行数
     */
    @Insert("INSERT INTO friend(user_id, friend_id, remark, status) " +
            "VALUES(#{userId}, #{friendId}, #{remark}, #{status})")
    int insert(Friend friend);

    /**
     * 删除好友（逻辑删除）
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     * @return 影响行数
     */
    @Update("UPDATE friend SET status = 2 WHERE user_id = #{userId} AND friend_id = #{friendId}")
    int delete(Long userId, Long friendId);

    /**
     * 修改备注名
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     * @param remark   备注名
     * @return 影响行数
     */
    @Update("UPDATE friend SET remark = #{remark} WHERE user_id = #{userId} AND friend_id = #{friendId}")
    int updateRemark(@Param("userId") Long userId, @Param("friendId") Long friendId, @Param("remark") String remark);

    /**
     * 查询用户的好友列表
     *
     * @param userId 用户ID
     * @return 好友关系列表
     */
    @Select("SELECT * FROM friend WHERE user_id = #{userId} AND status = 1")
    List<Friend> findFriendList(Long userId);

    /**
     * 查询好友关系
     *
     * @param userId   用户ID
     * @param friendId 好友ID
     * @return 好友关系对象
     */
    @Select("SELECT * FROM friend WHERE user_id = #{userId} AND friend_id = #{friendId} AND status = 1")
    Friend findFriend(Long userId, Long friendId);
}
