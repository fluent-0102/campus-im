package com.campus.im.client.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 好友数据模型
 * <p>
 * 客户端用于展示好友信息的模型类，包含好友基本信息和在线状态。
 * </p>
 * <p>
 * 负责人：李懿澔
 * </p>
 *
 * @author 李懿澔
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FriendModel {

    /** 好友ID */
    private Long friendId;

    /** 好友昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 备注名 */
    private String remark;

    /** 是否在线 */
    private boolean online;
}
