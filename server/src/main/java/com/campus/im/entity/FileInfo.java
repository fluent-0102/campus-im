package com.campus.im.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件信息实体类
 * <p>
 * 对应数据库 file_info 表，存储传输文件的元数据信息。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@Data
public class FileInfo {

    /** 主键 */
    private Long id;

    /** 文件唯一ID */
    private String fileId;

    /** 原始文件名 */
    private String fileName;

    /** 服务器存储路径 */
    private String filePath;

    /** 文件大小（字节） */
    private Long fileSize;

    /** MD5 校验值 */
    private String fileMd5;

    /** 发送者ID */
    private Long fromUserId;

    /** 接收者ID */
    private Long toUserId;

    /** 上传时间 */
    private LocalDateTime uploadTime;

    /** 过期时间（可选清理） */
    private LocalDateTime expireTime;
}
