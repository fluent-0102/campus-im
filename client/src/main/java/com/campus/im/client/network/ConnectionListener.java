package com.campus.im.client.network;

/**
 * 连接状态监听器接口
 * <p>
 * 定义客户端连接状态变化的回调方法，由 UI 控制器实现。
 * </p>
 * <p>
 * 负责人：李懿澔
 * </p>
 *
 * @author 李懿澔
 * @since 1.0.0
 */
public interface ConnectionListener {

    /**
     * 连接成功
     */
    void onConnected();

    /**
     * 连接断开
     *
     * @param reason 断开原因
     */
    void onDisconnected(String reason);

    /**
     * 正在重连
     *
     * @param retryCount 重试次数
     */
    void onReconnecting(int retryCount);
}
