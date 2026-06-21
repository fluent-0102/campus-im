package com.campus.im.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 好友关系实体类
 * <p>
 * 对应数据库 friend 表，存储用户之间的好友关系。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @author 岳涛
 * @since 1.0.0
 */
@Data
public class Friend {

    /** 主键 */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 好友ID */
    private Long friendId;

    /** 备注名 */
    private String remark;

    /** 状态：0待确认 1正常 2删除 */
    private Integer status;

    /** 添加时间 */
    private LocalDateTime createTime;
}
