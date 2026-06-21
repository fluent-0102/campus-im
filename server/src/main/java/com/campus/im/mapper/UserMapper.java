package com.campus.im.mapper;

import com.campus.im.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户 Mapper 接口
 * <p>
 * 提供用户表的数据库操作方法。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户对象
     */
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户对象
     */
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Long id);

    /**
     * 插入用户
     *
     * @param user 用户对象
     * @return 影响行数
     */
    @Insert("INSERT INTO user(username, password, nickname, avatar, status) " +
            "VALUES(#{username}, #{password}, #{nickname}, #{avatar}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    /**
     * 更新用户信息
     *
     * @param user 用户对象
     * @return 影响行数
     */
    @Update("UPDATE user SET nickname = #{nickname}, avatar = #{avatar}, status = #{status} WHERE id = #{id}")
    int update(User user);

    /**
     * 查询所有用户
     *
     * @return 用户列表
     */
    @Select("SELECT * FROM user WHERE status = 0")
    List<User> findAll();

    /**
     * 根据ID列表批量查询用户
     *
     * @param ids 用户ID列表
     * @return 用户列表
     */
    List<User> findByIds(@Param("ids") List<Long> ids);
}
