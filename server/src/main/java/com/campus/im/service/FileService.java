package com.campus.im.service;

import com.campus.im.entity.FileInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 * <p>
 * 定义文件上传、下载、断点续传等业务操作。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
public interface FileService {

    /**
     * 完整文件上传
     *
     * @param file       文件
     * @param fromUserId 发送者ID
     * @param toUserId   接收者ID
     * @return 文件信息
     */
    FileInfo uploadFile(MultipartFile file, Long fromUserId, Long toUserId);

    /**
     * 分块上传
     *
     * @param fileId 文件ID
     * @param offset 偏移量
     * @param chunk  文件块
     * @return 新的偏移量
     */
    long uploadChunk(String fileId, long offset, MultipartFile chunk);

    /**
     * 合并分块文件
     *
     * @param fileId 文件ID
     * @return 文件信息
     */
    FileInfo mergeFile(String fileId);

    /**
     * 获取文件信息
     *
     * @param fileId 文件ID
     * @return 文件信息
     */
    FileInfo getFileInfo(String fileId);

    /**
     * 获取文件存储路径
     *
     * @param fileId 文件ID
     * @return 文件路径
     */
    String getFilePath(String fileId);

    /**
     * 查询断点位置
     *
     * @param fileId 文件ID
     * @return 断点信息
     */
    FileInfo getResumeInfo(String fileId);
}
