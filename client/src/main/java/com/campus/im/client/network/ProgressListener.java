package com.campus.im.client.network;

/**
 * 文件传输进度监听器接口
 * <p>
 * 定义文件上传/下载进度的回调方法，由 UI 控制器实现。
 * </p>
 * <p>
 * 负责人：李懿澔
 * </p>
 *
 * @author 李懿澔
 * @since 1.0.0
 */
public interface ProgressListener {

    /**
     * 传输开始
     *
     * @param totalSize 文件总大小
     */
    void onStart(long totalSize);

    /**
     * 传输进度更新
     *
     * @param transferred 已传输大小
     * @param total       总大小
     * @param speed       传输速度（字节/秒）
     */
    void onProgress(long transferred, long total, long speed);

    /**
     * 传输完成
     */
    void onComplete();

    /**
     * 传输失败
     *
     * @param errorMsg 错误信息
     */
    void onError(String errorMsg);
}
