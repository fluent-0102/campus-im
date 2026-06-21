package com.campus.im.client.network;

import com.campus.im.protocol.JsonUtil;
import com.campus.im.protocol.Message;
import com.campus.im.protocol.MessageType;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * WebSocket 客户端封装
 * <p>
 * 封装 Java-WebSocket 库，提供连接管理、消息收发、断线重连、心跳保活等功能。
 * 是客户端与服务器实时通信的核心组件。
 * </p>
 * <p>
 * 负责人：李懿澔
 * </p>
 *
 * @author 李懿澔
 * @since 1.0.0
 */
public class ChatWebSocketClient extends WebSocketClient {

    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketClient.class);

    /** 最大重连次数 */
    private static final int MAX_RETRY = 3;

    /** 心跳间隔（秒） */
    private static final int HEARTBEAT_INTERVAL = 30;

    /** 当前用户ID */
    private String userId;

    /** 消息监听器 */
    private MessageListener messageListener;

    /** 连接监听器 */
    private ConnectionListener connectionListener;

    /** 重连次数 */
    private int retryCount = 0;

    /** 心跳定时器 */
    private ScheduledExecutorService heartbeatExecutor;

    /** 是否手动断开 */
    private boolean manualClose = false;

    /**
     * 构造方法
     *
     * @param serverUri 服务器URI
     */
    public ChatWebSocketClient(URI serverUri) {
        super(serverUri);
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        log.info("WebSocket 连接成功: {}", getURI());
        retryCount = 0;
        manualClose = false;
        if (connectionListener != null) {
            connectionListener.onConnected();
        }
        startHeartbeat();
    }

    @Override
    public void onMessage(String message) {
        log.debug("收到消息: {}", message);
        Message msg = JsonUtil.jsonToMessage(message);
        if (msg == null) {
            log.warn("消息解析失败: {}", message);
            return;
        }

        MessageType type = MessageType.fromString(msg.getType());
        if (type == null) {
            log.warn("未知消息类型: {}", msg.getType());
            return;
        }

        // 分发消息到监听器
        if (messageListener == null) return;

        switch (type) {
            case PRIVATE -> messageListener.onPrivateMessage(msg);
            case GROUP -> messageListener.onGroupMessage(msg);
            case FILE -> messageListener.onFileMessage(msg);
            case USER_ONLINE -> messageListener.onUserOnline(msg.getContent());
            case USER_OFFLINE -> messageListener.onUserOffline(msg.getContent());
            case ACK -> messageListener.onAck(msg.getContent());
            case OFFLINE_MSG -> messageListener.onOfflineMessage(msg);
            case ONLINE_USERS -> messageListener.onOnlineUsers(msg.getContent());
            case HEARTBEAT -> log.debug("收到心跳响应");
            default -> log.debug("未处理的消息类型: {}", type);
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        log.info("WebSocket 连接关闭: code={}, reason={}, remote={}", code, reason, remote);
        stopHeartbeat();

        if (connectionListener != null) {
            connectionListener.onDisconnected(reason);
        }

        // 非手动关闭时自动重连
        if (!manualClose && retryCount < MAX_RETRY) {
            retryCount++;
            log.info("尝试第 {} 次重连...", retryCount);
            if (connectionListener != null) {
                connectionListener.onReconnecting(retryCount);
            }
            scheduleReconnect();
        }
    }

    @Override
    public void onError(Exception ex) {
        log.error("WebSocket 错误", ex);
    }

    /**
     * 发送消息
     *
     * @param message 消息对象
     */
    public void sendMessage(Message message) {
        if (isOpen()) {
            String json = JsonUtil.toJson(message);
            send(json);
            log.debug("发送消息: {}", json);
        } else {
            log.warn("WebSocket 未连接，无法发送消息");
        }
    }

    /**
     * 发送登录消息
     *
     * @param userId 用户ID
     */
    public void sendLogin(String userId) {
        this.userId = userId;
        Message loginMsg = Message.of(MessageType.LOGIN.name(), userId, "server", "login");
        sendMessage(loginMsg);
    }

    /**
     * 发送私聊消息
     *
     * @param fromUserId 发送者ID
     * @param toUserId   接收者ID
     * @param content    消息内容
     */
    public void sendPrivateMessage(String fromUserId, String toUserId, String content) {
        Message msg = Message.of(MessageType.PRIVATE.name(), fromUserId, toUserId, content);
        sendMessage(msg);
    }

    /**
     * 发送群聊消息
     *
     * @param fromUserId 发送者ID
     * @param roomId     房间ID
     * @param content    消息内容
     */
    public void sendGroupMessage(String fromUserId, String roomId, String content) {
        Message msg = Message.of(MessageType.GROUP.name(), fromUserId, roomId, content);
        sendMessage(msg);
    }

    /**
     * 发送文件消息通知
     *
     * @param fromUserId 发送者ID
     * @param toUserId   接收者ID
     * @param fileInfo   文件信息JSON
     */
    public void sendFileMessage(String fromUserId, String toUserId, String fileInfo) {
        Message msg = Message.of(MessageType.FILE.name(), fromUserId, toUserId, fileInfo);
        sendMessage(msg);
    }

    /**
     * 发送登出消息
     *
     * @param userId 用户ID
     */
    public void sendLogout(String userId) {
        Message msg = Message.of(MessageType.LOGOUT.name(), userId, "server", "logout");
        sendMessage(msg);
    }

    /**
     * 手动关闭连接
     */
    public void closeManual() {
        manualClose = true;
        stopHeartbeat();
        if (userId != null) {
            sendLogout(userId);
        }
        close();
    }

    /**
     * 启动心跳定时器
     */
    private void startHeartbeat() {
        stopHeartbeat();
        heartbeatExecutor = Executors.newSingleThreadScheduledExecutor();
        heartbeatExecutor.scheduleAtFixedRate(() -> {
            if (isOpen()) {
                Message heartbeat = Message.heartbeat(userId != null ? userId : "client");
                sendMessage(heartbeat);
            }
        }, HEARTBEAT_INTERVAL, HEARTBEAT_INTERVAL, TimeUnit.SECONDS);
    }

    /**
     * 停止心跳定时器
     */
    private void stopHeartbeat() {
        if (heartbeatExecutor != null && !heartbeatExecutor.isShutdown()) {
            heartbeatExecutor.shutdown();
            heartbeatExecutor = null;
        }
    }

    /**
     * 定时重连
     */
    private void scheduleReconnect() {
        ScheduledExecutorService reconnectExecutor = Executors.newSingleThreadScheduledExecutor();
        reconnectExecutor.schedule(() -> {
            try {
                log.info("正在重连...");
                reconnect();
            } catch (Exception e) {
                log.error("重连失败", e);
            } finally {
                reconnectExecutor.shutdown();
            }
        }, 3, TimeUnit.SECONDS);
    }

    // ========== Getter / Setter ==========

    public void setMessageListener(MessageListener messageListener) {
        this.messageListener = messageListener;
    }

    public void setConnectionListener(ConnectionListener connectionListener) {
        this.connectionListener = connectionListener;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
