package com.campus.im.client.network;

import com.campus.im.protocol.JsonUtil;
import com.campus.im.protocol.Message;
import com.campus.im.protocol.MessageType;
import com.campus.im.protocol.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * 客户端管理器
 * <p>
 * 客户端核心管理类，整合 WebSocket 通信和 HTTP 请求，
 * 对外提供统一的 API 供 UI 层调用。管理用户会话、消息收发、文件传输等。
 * </p>
 * <p>
 * 负责人：李懿澔
 * </p>
 *
 * @author 李懿澔
 * @since 1.0.0
 */
public class ClientManager {

    private static final Logger log = LoggerFactory.getLogger(ClientManager.class);

    /** WebSocket 客户端 */
    private ChatWebSocketClient wsClient;

    /** HTTP 客户端 */
    private HttpClientUtil httpClient;

    /** 当前登录用户ID */
    private Long currentUserId;

    /** 当前登录用户昵称 */
    private String currentUserNickname;

    /** 消息监听器 */
    private MessageListener messageListener;

    /** 连接监听器 */
    private ConnectionListener connectionListener;

    /** WebSocket 服务器地址 */
    private String wsServerUrl;

    /** HTTP 服务器地址 */
    private String httpServerUrl;

    /**
     * 构造方法
     *
     * @param wsServerUrl   WebSocket服务器地址（如 ws://192.168.1.100:8080/ws/chat）
     * @param httpServerUrl HTTP服务器地址（如 http://192.168.1.100:8081）
     */
    public ClientManager(String wsServerUrl, String httpServerUrl) {
        this.wsServerUrl = wsServerUrl;
        this.httpServerUrl = httpServerUrl;
        this.httpClient = new HttpClientUtil(httpServerUrl);
    }

    // ==================== 用户相关 ====================

    /**
     * 用户注册
     *
     * @param username 用户名
     * @param password 密码
     * @param nickname 昵称
     * @return Result
     */
    public Result register(String username, String password, String nickname) {
        Map<String, Object> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);
        body.put("nickname", nickname);
        return httpClient.post("/api/user/register", body);
    }

    /**
     * 用户登录
     * <p>
     * 先通过 HTTP 登录获取用户信息，再建立 WebSocket 连接。
     * </p>
     *
     * @param username 用户名
     * @param password 密码
     * @return Result
     */
    public Result login(String username, String password) {
        Map<String, Object> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);
        Result result = httpClient.post("/api/user/login", body);

        if (result.isSuccess() && result.getData() != null) {
            // 解析用户信息
            Map<String, Object> userInfo = JsonUtil.fromJson(
                    JsonUtil.toJson(result.getData()), Map.class);
            if (userInfo != null) {
                currentUserId = Long.parseLong(userInfo.get("id").toString());
                currentUserNickname = userInfo.get("nickname").toString();

                // 建立 WebSocket 连接
                connectWebSocket();
            }
        }
        return result;
    }

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return Result
     */
    public Result getUserInfo(Long userId) {
        return httpClient.get("/api/user/info/" + userId);
    }

    /**
     * 获取在线用户列表
     *
     * @return Result
     */
    public Result getOnlineUsers() {
        return httpClient.get("/api/user/online");
    }

    // ==================== 好友相关 ====================

    /**
     * 添加好友
     *
     * @param friendId 好友ID
     * @param remark   备注
     * @return Result
     */
    public Result addFriend(Long friendId, String remark) {
        Map<String, Object> body = new HashMap<>();
        body.put("userId", currentUserId);
        body.put("friendId", friendId);
        body.put("remark", remark);
        return httpClient.post("/api/friend/add", body);
    }

    /**
     * 删除好友
     *
     * @param friendId 好友ID
     * @return Result
     */
    public Result deleteFriend(Long friendId) {
        Map<String, Object> body = new HashMap<>();
        body.put("userId", currentUserId);
        body.put("friendId", friendId);
        return httpClient.post("/api/friend/delete", body);
    }

    /**
     * 修改备注名
     *
     * @param friendId 好友ID
     * @param remark   新备注
     * @return Result
     */
    public Result updateRemark(Long friendId, String remark) {
        Map<String, Object> body = new HashMap<>();
        body.put("userId", currentUserId);
        body.put("friendId", friendId);
        body.put("remark", remark);
        return httpClient.put("/api/friend/remark", body);
    }

    /**
     * 获取好友列表
     *
     * @return Result
     */
    public Result getFriendList() {
        return httpClient.get("/api/friend/list?userId=" + currentUserId);
    }

    // ==================== 群聊相关 ====================

    /**
     * 创建群聊房间
     *
     * @param roomName 房间名称
     * @return Result
     */
    public Result createRoom(String roomName) {
        Map<String, Object> body = new HashMap<>();
        body.put("creatorId", currentUserId);
        body.put("roomName", roomName);
        return httpClient.post("/api/room/create", body);
    }

    /**
     * 加入房间
     *
     * @param roomId 房间ID
     * @return Result
     */
    public Result joinRoom(Long roomId) {
        Map<String, Object> body = new HashMap<>();
        body.put("userId", currentUserId);
        body.put("roomId", roomId);
        return httpClient.post("/api/room/join", body);
    }

    /**
     * 退出房间
     *
     * @param roomId 房间ID
     * @return Result
     */
    public Result leaveRoom(Long roomId) {
        Map<String, Object> body = new HashMap<>();
        body.put("userId", currentUserId);
        body.put("roomId", roomId);
        return httpClient.post("/api/room/leave", body);
    }

    /**
     * 获取房间列表
     *
     * @return Result
     */
    public Result getRoomList() {
        return httpClient.get("/api/room/list?userId=" + currentUserId);
    }

    /**
     * 获取房间成员
     *
     * @param roomId 房间ID
     * @return Result
     */
    public Result getRoomMembers(Long roomId) {
        return httpClient.get("/api/room/members?roomId=" + roomId);
    }

    // ==================== 消息相关 ====================

    /**
     * 发送私聊消息
     *
     * @param toUserId 接收者ID
     * @param content  消息内容
     */
    public void sendPrivateMessage(Long toUserId, String content) {
        if (wsClient != null && wsClient.isOpen()) {
            wsClient.sendPrivateMessage(
                    String.valueOf(currentUserId),
                    String.valueOf(toUserId),
                    content
            );
        } else {
            log.warn("WebSocket 未连接，无法发送私聊消息");
        }
    }

    /**
     * 发送群聊消息
     *
     * @param roomId  房间ID
     * @param content 消息内容
     */
    public void sendGroupMessage(Long roomId, String content) {
        if (wsClient != null && wsClient.isOpen()) {
            wsClient.sendGroupMessage(
                    String.valueOf(currentUserId),
                    String.valueOf(roomId),
                    content
            );
        } else {
            log.warn("WebSocket 未连接，无法发送群聊消息");
        }
    }

    /**
     * 获取私聊历史消息
     *
     * @param targetId 对方用户ID
     * @param page     页码
     * @param size     每页条数
     * @return Result
     */
    public Result getPrivateHistory(Long targetId, int page, int size) {
        return httpClient.get("/api/message/history?userId=" + currentUserId +
                "&targetId=" + targetId + "&page=" + page + "&size=" + size);
    }

    /**
     * 获取群聊历史消息
     *
     * @param roomId 房间ID
     * @param page   页码
     * @param size   每页条数
     * @return Result
     */
    public Result getGroupHistory(Long roomId, int page, int size) {
        return httpClient.get("/api/message/groupHistory?roomId=" + roomId +
                "&page=" + page + "&size=" + size);
    }

    // ==================== 文件传输 ====================

    /**
     * 上传文件
     *
     * @param file     文件
     * @param toUserId 接收者ID
     * @param listener 进度监听器
     * @return Result
     */
    public Result uploadFile(File file, Long toUserId, ProgressListener listener) {
        return httpClient.uploadFile(file, currentUserId, toUserId, listener);
    }

    /**
     * 下载文件
     *
     * @param fileId   文件ID
     * @param savePath 保存路径
     * @param listener 进度监听器
     * @return 下载成功返回 true
     */
    public boolean downloadFile(String fileId, String savePath, ProgressListener listener) {
        return httpClient.downloadFile(fileId, savePath, listener);
    }

    /**
     * 发送文件消息通知
     *
     * @param toUserId  接收者ID
     * @param fileInfo  文件信息JSON
     */
    public void sendFileMessage(Long toUserId, String fileInfo) {
        if (wsClient != null && wsClient.isOpen()) {
            wsClient.sendFileMessage(
                    String.valueOf(currentUserId),
                    String.valueOf(toUserId),
                    fileInfo
            );
        }
    }

    // ==================== 连接管理 ====================

    /**
     * 建立 WebSocket 连接
     */
    private void connectWebSocket() {
        try {
            URI uri = new URI(wsServerUrl);
            wsClient = new ChatWebSocketClient(uri);
            wsClient.setMessageListener(messageListener);
            wsClient.setConnectionListener(connectionListener);
            wsClient.setUserId(String.valueOf(currentUserId));
            wsClient.connectBlocking();

            // 连接成功后发送登录消息
            Thread.sleep(500);
            if (wsClient.isOpen()) {
                wsClient.sendLogin(String.valueOf(currentUserId));
            }
        } catch (Exception e) {
            log.error("WebSocket 连接失败", e);
            if (connectionListener != null) {
                connectionListener.onDisconnected(e.getMessage());
            }
        }
    }

    /**
     * 登出
     */
    public void logout() {
        if (wsClient != null) {
            wsClient.closeManual();
            wsClient = null;
        }
        currentUserId = null;
        currentUserNickname = null;
    }

    // ==================== Getter / Setter ====================

    public Long getCurrentUserId() {
        return currentUserId;
    }

    public String getCurrentUserNickname() {
        return currentUserNickname;
    }

    public boolean isConnected() {
        return wsClient != null && wsClient.isOpen();
    }

    public void setMessageListener(MessageListener messageListener) {
        this.messageListener = messageListener;
        if (wsClient != null) {
            wsClient.setMessageListener(messageListener);
        }
    }

    public void setConnectionListener(ConnectionListener connectionListener) {
        this.connectionListener = connectionListener;
        if (wsClient != null) {
            wsClient.setConnectionListener(connectionListener);
        }
    }
}
