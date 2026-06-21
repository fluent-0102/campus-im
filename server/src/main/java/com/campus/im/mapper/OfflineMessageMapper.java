package com.campus.im.mapper;

import com.campus.im.entity.OfflineMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 离线消息 Mapper 接口
 * <p>
 * 提供离线消息表的数据库操作方法。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@Mapper
public interface OfflineMessageMapper {

    /**
     * 插入离线消息
     *
     * @param message 离线消息对象
     * @return 影响行数
     */
    @Insert("INSERT INTO offline_message(user_id, msg_id, msg_type, from_user_id, content) " +
            "VALUES(#{userId}, #{msgId}, #{msgType}, #{fromUserId}, #{content})")
    int insert(OfflineMessage message);

    /**
     * 查询用户的离线消息
     *
     * @param userId 用户ID
     * @return 离线消息列表
     */
    @Select("SELECT * FROM offline_message WHERE user_id = #{userId} ORDER BY create_time ASC")
    List<OfflineMessage> findByUserId(Long userId);

    /**
     * 删除已推送的离线消息
     *
     * @param id 离线消息ID
     * @return 影响行数
     */
    @Delete("DELETE FROM offline_message WHERE id = #{id}")
    int deleteById(Long id);

    /**
     * 批量删除离线消息
     *
     * @param ids ID列表
     * @return 影响行数
     */
    int batchDelete(@Param("ids") List<Long> ids);

    /**
     * 统计用户离线消息数量
     *
     * @param userId 用户ID
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM offline_message WHERE user_id = #{userId}")
    int countByUserId(Long userId);
}
