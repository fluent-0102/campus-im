package com.campus.im.client.controller;

import com.campus.im.client.model.ChatMessage;
import com.campus.im.client.network.ClientManager;
import com.campus.im.protocol.JsonUtil;
import com.campus.im.protocol.Message;
import com.campus.im.protocol.MessageType;
import com.campus.im.protocol.Result;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 主界面控制器
 * <p>
 * 客户端主界面控制器，管理好友列表、群聊列表、聊天区域、消息收发等。
 * 实现 MessageListener 接口接收服务器推送的消息。
 * </p>
 * <p>
 * 负责人：吕昊燃
 * </p>
 *
 * @author 吕昊燃
 * @since 1.0.0
 */
public class MainController implements Initializable, com.campus.im.client.network.MessageListener {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);

    // ==================== FXML 控件 ====================

    @FXML
    private Label userInfoLabel;

    @FXML
    private ListView<Map<String, Object>> friendListView;

    @FXML
    private ListView<Map<String, Object>> roomListView;

    @FXML
    private ListView<Map<String, Object>> onlineUserListView;

    @FXML
    private TextArea chatArea;

    @FXML
    private TextField messageInputField;

    @FXML
    private Button sendButton;

    @FXML
    private Button fileButton;

    @FXML
    private Label chatTitleLabel;

    @FXML
    private TabPane chatTabPane;

    // ==================== 状态变量 ====================

    /** 客户端管理器 */
    private ClientManager clientManager;

    /** 当前选中的聊天对象 */
    private String currentChatType = "private"; // private 或 group
    private Long currentChatTargetId;

    /** 聊天记录缓存：key = "type_targetId" */
    private final Map<String, List<ChatMessage>> chatHistoryMap = new HashMap<>();

    /** 在线用户列表数据 */
    private final ObservableList<Map<String, Object>> onlineUserList = FXCollections.observableArrayList();

    /** 好友列表数据 */
    private final ObservableList<Map<String, Object>> friendList = FXCollections.observableArrayList();

    /** 群聊列表数据 */
    private final ObservableList<Map<String, Object>> roomList = FXCollections.observableArrayList();

    /** 时间格式化 */
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // 初始化列表
        friendListView.setItems(friendList);
        roomListView.setItems(roomList);
        onlineUserListView.setItems(onlineUserList);

        // 设置列表单元格工厂
        friendListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Map<String, Object> item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    String name = item.get("remark") != null ? item.get("remark").toString() : item.get("nickname").toString();
                    boolean online = Boolean.parseBoolean(item.get("online").toString());
                    setText(name + (online ? " [在线]" : " [离线]"));
                    setStyle(online ? "-fx-text-fill: green;" : "-fx-text-fill: gray;");
                }
            }
        });

        roomListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Map<String, Object> item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.get("roomName") + " (" + item.get("memberCount") + "人)");
                }
            }
        });

        onlineUserListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Map<String, Object> item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.get("nickname").toString());
                }
            }
        });

        // 列表选择事件
        friendListView.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                currentChatType = "private";
                currentChatTargetId = Long.parseLong(newVal.get("friendId").toString());
                chatTitleLabel.setText("与 " + (newVal.get("remark") != null ? newVal.get("remark") : newVal.get("nickname")) + " 聊天");
                refreshChatArea();
            }
        });

        roomListView.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                currentChatType = "group";
                currentChatTargetId = Long.parseLong(newVal.get("roomId").toString());
                chatTitleLabel.setText("群聊: " + newVal.get("roomName"));
                refreshChatArea();
            }
        });

        onlineUserListView.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                // 双击在线用户可以快速发起私聊
                currentChatType = "private";
                currentChatTargetId = Long.parseLong(newVal.get("id").toString());
                chatTitleLabel.setText("与 " + newVal.get("nickname") + " 聊天");
                refreshChatArea();
            }
        });

        // 消息输入框回车发送
        messageInputField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleSendMessage();
            }
        });
    }

    /**
     * 初始化客户端管理器
     *
     * @param clientManager 客户端管理器
     */
    public void initClient(ClientManager clientManager) {
        this.clientManager = clientManager;
        clientManager.setMessageListener(this);

        // 显示用户信息
        userInfoLabel.setText("当前用户: " + clientManager.getCurrentUserNickname() +
                " (ID: " + clientManager.getCurrentUserId() + ")");

        // 加载数据
        loadFriendList();
        loadRoomList();
        loadOnlineUsers();
    }

    // ==================== 数据加载 ====================

    /**
     * 加载好友列表
     */
    private void loadFriendList() {
        new Thread(() -> {
            Result result = clientManager.getFriendList();
            Platform.runLater(() -> {
                if (result.isSuccess() && result.getData() != null) {
                    List<Map> list = JsonUtil.fromJson(JsonUtil.toJson(result.getData()), List.class);
                    friendList.clear();
                    if (list != null) {
                        for (Object item : list) {
                            Map<String, Object> map = JsonUtil.fromJson(JsonUtil.toJson(item), Map.class);
                            if (map != null) {
                                friendList.add(map);
                            }
                        }
                    }
                }
            });
        }).start();
    }

    /**
     * 加载群聊列表
     */
    private void loadRoomList() {
        new Thread(() -> {
            Result result = clientManager.getRoomList();
            Platform.runLater(() -> {
                if (result.isSuccess() && result.getData() != null) {
                    List<Map> list = JsonUtil.fromJson(JsonUtil.toJson(result.getData()), List.class);
                    roomList.clear();
                    if (list != null) {
                        for (Object item : list) {
                            Map<String, Object> map = JsonUtil.fromJson(JsonUtil.toJson(item), Map.class);
                            if (map != null) {
                                roomList.add(map);
                            }
                        }
                    }
                }
            });
        }).start();
    }

    /**
     * 加载在线用户列表
     */
    private void loadOnlineUsers() {
        new Thread(() -> {
            Result result = clientManager.getOnlineUsers();
            Platform.runLater(() -> {
                if (result.isSuccess() && result.getData() != null) {
                    List<Map> list = JsonUtil.fromJson(JsonUtil.toJson(result.getData()), List.class);
                    onlineUserList.clear();
                    if (list != null) {
                        for (Object item : list) {
                            Map<String, Object> map = JsonUtil.fromJson(JsonUtil.toJson(item), Map.class);
                            if (map != null) {
                                onlineUserList.add(map);
                            }
                        }
                    }
                }
            });
        }).start();
    }

    // ==================== 消息发送 ====================

    /**
     * 处理发送消息
     */
    @FXML
    private void handleSendMessage() {
        String content = messageInputField.getText().trim();
        if (content.isEmpty()) {
            return;
        }
        if (currentChatTargetId == null) {
            showAlert("请先选择聊天对象");
            return;
        }
        if (!clientManager.isConnected()) {
            showAlert("未连接服务器");
            return;
        }

        // 创建消息记录
        String msgId = UUID.randomUUID().toString().replace("-", "");
        ChatMessage msg = ChatMessage.sent(msgId, currentChatType, currentChatTargetId, content, System.currentTimeMillis());
        addChatMessage(msg);
        refreshChatArea();

        // 发送消息
        if ("private".equals(currentChatType)) {
            clientManager.sendPrivateMessage(currentChatTargetId, content);
        } else {
            clientManager.sendGroupMessage(currentChatTargetId, content);
        }

        // 清空输入框
        messageInputField.clear();
    }

    /**
     * 处理发送文件
     */
    @FXML
    private void handleSendFile() {
        if (currentChatTargetId == null || !"private".equals(currentChatType)) {
            showAlert("请先选择私聊对象");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择文件");
        File file = fileChooser.showOpenDialog(sendButton.getScene().getWindow());

        if (file != null) {
            new Thread(() -> {
                try {
                    // 上传文件
                    Result result = clientManager.uploadFile(file, currentChatTargetId, null);

                    Platform.runLater(() -> {
                        if (result.isSuccess()) {
                            // 发送文件消息通知
                            Map<String, Object> fileInfo = JsonUtil.fromJson(JsonUtil.toJson(result.getData()), Map.class);
                            if (fileInfo != null) {
                                clientManager.sendFileMessage(currentChatTargetId, JsonUtil.toJson(fileInfo));
                                // 在聊天区域显示文件消息
                                ChatMessage msg = ChatMessage.sent(
                                        UUID.randomUUID().toString().replace("-", ""),
                                        "private",
                                        currentChatTargetId,
                                        "[文件] " + file.getName(),
                                        System.currentTimeMillis()
                                );
                                addChatMessage(msg);
                            }
                            showAlert("文件发送成功");
                        } else {
                            showAlert("文件发送失败: " + result.getMsg());
                        }
                    });
                } catch (Exception e) {
                    log.error("文件发送失败", e);
                    Platform.runLater(() -> showAlert("文件发送失败: " + e.getMessage()));
                }
            }).start();
        }
    }

    /**
     * 处理添加好友
     */
    @FXML
    private void handleAddFriend() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("添加好友");
        dialog.setHeaderText("请输入好友ID：");
        dialog.setContentText("好友ID：");

        dialog.showAndWait().ifPresent(friendIdStr -> {
            try {
                Long friendId = Long.parseLong(friendIdStr.trim());
                new Thread(() -> {
                    Result result = clientManager.addFriend(friendId, null);
                    Platform.runLater(() -> {
                        if (result.isSuccess()) {
                            showAlert("添加好友成功");
                            loadFriendList();
                        } else {
                            showAlert("添加好友失败: " + result.getMsg());
                        }
                    });
                }).start();
            } catch (NumberFormatException e) {
                showAlert("请输入有效的ID");
            }
        });
    }

    /**
     * 处理创建群聊
     */
    @FXML
    private void handleCreateRoom() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("创建群聊");
        dialog.setHeaderText("请输入群聊名称：");
        dialog.setContentText("群名称：");

        dialog.showAndWait().ifPresent(roomName -> {
            if (!roomName.trim().isEmpty()) {
                new Thread(() -> {
                    Result result = clientManager.createRoom(roomName.trim());
                    Platform.runLater(() -> {
                        if (result.isSuccess()) {
                            showAlert("创建群聊成功");
                            loadRoomList();
                        } else {
                            showAlert("创建群聊失败: " + result.getMsg());
                        }
                    });
                }).start();
            }
        });
    }

    /**
     * 处理加入群聊
     */
    @FXML
    private void handleJoinRoom() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("加入群聊");
        dialog.setHeaderText("请输入群聊ID：");
        dialog.setContentText("群ID：");

        dialog.showAndWait().ifPresent(roomIdStr -> {
            try {
                Long roomId = Long.parseLong(roomIdStr.trim());
                new Thread(() -> {
                    Result result = clientManager.joinRoom(roomId);
                    Platform.runLater(() -> {
                        if (result.isSuccess()) {
                            showAlert("加入群聊成功");
                            loadRoomList();
                        } else {
                            showAlert("加入群聊失败: " + result.getMsg());
                        }
                    });
                }).start();
            } catch (NumberFormatException e) {
                showAlert("请输入有效的群ID");
            }
        });
    }

    /**
     * 处理退出登录
     */
    @FXML
    private void handleLogout() {
        if (clientManager != null) {
            clientManager.logout();
        }
        // 关闭窗口
        Stage stage = (Stage) userInfoLabel.getScene().getWindow();
        stage.close();
    }

    // ==================== MessageListener 实现 ====================

    @Override
    public void onPrivateMessage(Message message) {
        Platform.runLater(() -> {
            Long fromId = Long.parseLong(message.getFrom());
            ChatMessage msg = ChatMessage.received(
                    message.getMsgId(),
                    "private",
                    fromId,
                    message.getContent(),
                    message.getTimestamp()
            );
            msg.setFromNickname("用户" + fromId);
            addChatMessage(msg);

            // 如果当前正在和该用户聊天，则刷新显示
            if ("private".equals(currentChatType) && currentChatTargetId != null && currentChatTargetId.equals(fromId)) {
                refreshChatArea();
            }
        });
    }

    @Override
    public void onGroupMessage(Message message) {
        Platform.runLater(() -> {
            Long roomId = Long.parseLong(message.getTo());
            Long fromId = Long.parseLong(message.getFrom());
            ChatMessage msg = ChatMessage.received(
                    message.getMsgId(),
                    "group",
                    fromId,
                    message.getContent(),
                    message.getTimestamp()
            );
            msg.setFromNickname("用户" + fromId);
            addChatMessage(msg);

            // 如果当前正在该群聊，则刷新显示
            if ("group".equals(currentChatType) && currentChatTargetId != null && currentChatTargetId.equals(roomId)) {
                refreshChatArea();
            }
        });
    }

    @Override
    public void onFileMessage(Message message) {
        Platform.runLater(() -> {
            ChatMessage msg = ChatMessage.received(
                    message.getMsgId(),
                    "private",
                    Long.parseLong(message.getFrom()),
                    "[收到文件] " + message.getContent(),
                    message.getTimestamp()
            );
            addChatMessage(msg);
            refreshChatArea();
        });
    }

    @Override
    public void onUserOnline(String userId) {
        Platform.runLater(() -> {
            // 刷新在线用户列表
            loadOnlineUsers();
            // 刷新好友列表在线状态
            loadFriendList();
        });
    }

    @Override
    public void onUserOffline(String userId) {
        Platform.runLater(() -> {
            loadOnlineUsers();
            loadFriendList();
        });
    }

    @Override
    public void onAck(String msgId) {
        // 消息发送确认
        log.debug("收到ACK: {}", msgId);
    }

    @Override
    public void onOfflineMessage(Message message) {
        Platform.runLater(() -> {
            ChatMessage msg = ChatMessage.received(
                    message.getMsgId(),
                    "private",
                    Long.parseLong(message.getFrom()),
                    "[离线消息] " + message.getContent(),
                    message.getTimestamp()
            );
            addChatMessage(msg);
            refreshChatArea();
        });
    }

    @Override
    public void onOnlineUsers(String content) {
        loadOnlineUsers();
    }

    // ==================== 辅助方法 ====================

    /**
     * 添加聊天消息到历史记录
     *
     * @param msg 消息
     */
    private void addChatMessage(ChatMessage msg) {
        String key = currentChatType + "_" + currentChatTargetId;
        chatHistoryMap.computeIfAbsent(key, k -> new ArrayList<>()).add(msg);
    }

    /**
     * 刷新聊天区域显示
     */
    private void refreshChatArea() {
        if (currentChatTargetId == null) {
            chatArea.clear();
            return;
        }
        String key = currentChatType + "_" + currentChatTargetId;
        List<ChatMessage> history = chatHistoryMap.get(key);
        if (history == null || history.isEmpty()) {
            chatArea.clear();
            chatArea.appendText("暂无消息记录\n");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (ChatMessage msg : history) {
            String time = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new java.util.Date(msg.getTimestamp()));
            if (msg.isMine()) {
                sb.append("[").append(time).append("] 我: ").append(msg.getContent()).append("\n");
            } else {
                String name = msg.getFromNickname() != null ? msg.getFromNickname() : "对方";
                sb.append("[").append(time).append("] ").append(name).append(": ").append(msg.getContent()).append("\n");
            }
        }
        chatArea.setText(sb.toString());
        chatArea.setScrollTop(Double.MAX_VALUE);
    }

    /**
     * 显示提示框
     *
     * @param msg 消息
     */
    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("提示");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
