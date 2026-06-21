package com.campus.im.client.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件传输任务数据模型
 * <p>
 * 客户端用于跟踪文件传输进度的模型类，支持上传和下载。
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
public class FileTask {

    /** 任务ID */
    private String taskId;

    /** 文件ID */
    private String fileId;

    /** 文件名 */
    private String fileName;

    /** 文件路径（本地） */
    private String filePath;

    /** 文件总大小（字节） */
    private long totalSize;

    /** 已传输大小（字节） */
    private long transferredSize;

    /** 传输方向：UPLOAD上传 DOWNLOAD下载 */
    private String direction;

    /** 状态：PENDING等待中 TRANSFERRING传输中 COMPLETED已完成 FAILED失败 PAUSED已暂停 */
    private String status;

    /** 接收者ID（上传时） */
    private Long toUserId;

    /** 传输速度（字节/秒） */
    private long speed;

    /** 剩余时间（秒） */
    private long remainingTime;

    /**
     * 获取传输进度百分比
     *
     * @return 进度百分比（0-100）
     */
    public double getProgress() {
        if (totalSize <= 0) {
            return 0;
        }
        return (double) transferredSize / totalSize * 100;
    }
}
