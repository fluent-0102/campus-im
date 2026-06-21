package com.campus.im.netty;

import com.campus.im.protocol.Message;
import com.campus.im.protocol.MessageType;
import com.campus.im.protocol.JsonUtil;
import com.campus.im.entity.OfflineMessage;
import com.campus.im.entity.User;
import com.campus.im.service.MessageService;
import com.campus.im.service.OfflineMessageService;
import com.campus.im.service.RoomService;
import com.campus.im.service.UserService;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.UUID;

/**
 * WebSocket 消息处理器
 * <p>
 * 处理客户端发送的 WebSocket 消息，包括登录、私聊、群聊、文件通知、心跳等。
 * 核心职责：消息解析、路由分发、在线状态管理、消息存储。
 * </p>
 * <p>
 * 负责人：刘晨阳
 * </p>
 *
 * @author 刘晨阳
 * @since 1.0.0
 */
@Component
@ChannelHandler.Sharable
public class WebSocketFrameHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    private static final Logger log = LoggerFactory.getLogger(WebSocketFrameHandler.class);

    @Resource
    private OnlineManager onlineManager;

    @Resource
    private MessageService messageService;

    @Resource
    private RoomService roomService;

    @Resource
    private OfflineMessageService offlineMessageService;

    @Resource
    private UserService userService;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame frame) {
        String json = frame.text();
        log.debug("收到消息: {}", json);

        Message message = JsonUtil.jsonToMessage(json);
        if (message == null) {
            log.warn("消息解析失败: {}", json);
            return;
        }

        MessageType type = MessageType.fromString(message.getType());
        if (type == null) {
            log.warn("未知消息类型: {}", message.getType());
            return;
        }

        switch (type) {
            case LOGIN -> handleLogin(ctx, message);
            case LOGOUT -> handleLogout(ctx, message);
            case PRIVATE -> handlePrivateMessage(ctx, message);
            case GROUP -> handleGroupMessage(ctx, message);
            case FILE -> handleFileMessage(ctx, message);
            case HEARTBEAT -> handleHeartbeat(ctx, message);
            default -> log.warn("未处理的消息类型: {}", type);
        }
    }

    /**
     * 处理登录消息
     */
    private void handleLogin(ChannelHandlerContext ctx, Message message) {
        String userId = message.getFrom();
        onlineManager.addUser(userId, ctx.channel());

        // 广播用户上线通知
        broadcastUserStatus(userId, MessageType.USER_ONLINE);

        // 推送在线用户列表
        sendOnlineUsers(ctx.channel(), userId);

        // 推送离线消息
        pushOfflineMessages(ctx.channel(), userId);

        // 返回登录成功 ACK
        ctx.channel().writeAndFlush(new TextWebSocketFrame(
                JsonUtil.toJson(Message.ack(userId, message.getMsgId()))));
    }

    /**
     * 处理登出消息
     */
    private void handleLogout(ChannelHandlerContext ctx, Message message) {
        String userId = message.getFrom();
        onlineManager.removeUser(userId);
        broadcastUserStatus(userId, MessageType.USER_OFFLINE);
    }

    /**
     * 处理私聊消息
     */
    private void handlePrivateMessage(ChannelHandlerContext ctx, Message message) {
        String fromUserId = message.getFrom();
        String toUserId = message.getTo();

        // 保存消息记录
        saveMessageRecord(message, 0);

        // 检查目标是否在线
        if (onlineManager.isOnline(toUserId)) {
            Channel targetChannel = onlineManager.getChannel(toUserId);
            targetChannel.writeAndFlush(new TextWebSocketFrame(JsonUtil.toJson(message)));
        } else {
            // 目标离线，存入离线消息
            saveOfflineMessage(message, toUserId);
        }

        // 返回 ACK 给发送方
        ctx.channel().writeAndFlush(new TextWebSocketFrame(
                JsonUtil.toJson(Message.ack(fromUserId, message.getMsgId()))));
    }

    /**
     * 处理群聊消息
     */
    private void handleGroupMessage(ChannelHandlerContext ctx, Message message) {
        String fromUserId = message.getFrom();
        String roomId = message.getTo();

        // 保存消息记录
        saveMessageRecord(message, 1);

        // 获取房间成员并广播
        try {
            Long rid = Long.parseLong(roomId);
            List<Long> memberIds = roomService.getRoomMemberIds(rid);
            for (Long memberId : memberIds) {
                String memberIdStr = String.valueOf(memberId);
                // 不给发送者自己转发（发送者本地已显示）
                if (memberIdStr.equals(fromUserId)) continue;
                if (onlineManager.isOnline(memberIdStr)) {
                    Channel ch = onlineManager.getChannel(memberIdStr);
                    ch.writeAndFlush(new TextWebSocketFrame(JsonUtil.toJson(message)));
                } else {
                    // 离线成员存入离线消息
                    saveOfflineMessage(message, memberIdStr);
                }
            }
        } catch (NumberFormatException e) {
            log.error("无效的房间ID: {}", roomId);
        }

        // 返回 ACK
        ctx.channel().writeAndFlush(new TextWebSocketFrame(
                JsonUtil.toJson(Message.ack(fromUserId, message.getMsgId()))));
    }

    /**
     * 处理文件消息通知
     */
    private void handleFileMessage(ChannelHandlerContext ctx, Message message) {
        String toUserId = message.getTo();

        // 保存消息记录
        saveMessageRecord(message, 0);

        // 转发文件通知给接收方
        if (onlineManager.isOnline(toUserId)) {
            Channel targetChannel = onlineManager.getChannel(toUserId);
            targetChannel.writeAndFlush(new TextWebSocketFrame(JsonUtil.toJson(message)));
        } else {
            saveOfflineMessage(message, toUserId);
        }

        // 返回 ACK
        ctx.channel().writeAndFlush(new TextWebSocketFrame(
                JsonUtil.toJson(Message.ack(message.getFrom(), message.getMsgId()))));
    }

    /**
     * 处理心跳消息
     */
    private void handleHeartbeat(ChannelHandlerContext ctx, Message message) {
        Message ack = Message.heartbeat("server");
        ack.setContent("pong");
        ctx.channel().writeAndFlush(new TextWebSocketFrame(JsonUtil.toJson(ack)));
    }

    /**
     * 推送在线用户列表
     */
    private void sendOnlineUsers(Channel channel, String userId) {
        List<User> onlineUsers = userService.getOnlineUsers();
        Message msg = Message.of(MessageType.ONLINE_USERS.name(), "server", userId, JsonUtil.toJson(onlineUsers));
        channel.writeAndFlush(new TextWebSocketFrame(JsonUtil.toJson(msg)));
    }

    /**
     * 推送离线消息
     */
    private void pushOfflineMessages(Channel channel, String userId) {
        try {
            Long uid = Long.parseLong(userId);
            List<OfflineMessage> offlineMessages = offlineMessageService.getOfflineMessages(uid);
            if (offlineMessages == null || offlineMessages.isEmpty()) return;

            for (OfflineMessage om : offlineMessages) {
                Message msg = Message.of(MessageType.OFFLINE_MSG.name(),
                        String.valueOf(om.getFromUserId()),
                        userId,
                        om.getContent(),
                        om.getMsgId());
                channel.writeAndFlush(new TextWebSocketFrame(JsonUtil.toJson(msg)));
            }

            // 删除已推送的离线消息
            List<Long> ids = offlineMessages.stream().map(OfflineMessage::getId).toList();
            offlineMessageService.deleteOfflineMessages(ids);

            log.info("推送 {} 条离线消息给用户 {}", offlineMessages.size(), userId);
        } catch (Exception e) {
            log.error("推送离线消息失败: userId={}", userId, e);
        }
    }

    /**
     * 广播用户上下线状态
     */
    private void broadcastUserStatus(String userId, MessageType type) {
        Message msg = Message.of(type.name(), "server", "all", userId);
        String json = JsonUtil.toJson(msg);
        for (Channel channel : onlineManager.getAllChannels()) {
            channel.writeAndFlush(new TextWebSocketFrame(json));
        }
    }

    /**
     * 保存消息记录到数据库
     */
    private void saveMessageRecord(Message message, int msgType) {
        try {
            com.campus.im.entity.Message record = new com.campus.im.entity.Message();
            record.setMsgId(message.getMsgId());
            record.setMsgType(msgType);
            record.setFromUserId(Long.parseLong(message.getFrom()));
            if (msgType == 0) {
                record.setToUserId(Long.parseLong(message.getTo()));
            } else {
                record.setToRoomId(Long.parseLong(message.getTo()));
            }
            record.setContentType(0);
            record.setContent(message.getContent());
            messageService.saveMessage(record);
        } catch (Exception e) {
            log.error("保存消息记录失败", e);
        }
    }

    /**
     * 保存离线消息
     */
    private void saveOfflineMessage(Message message, String toUserId) {
        try {
            OfflineMessage om = new OfflineMessage();
            om.setUserId(Long.parseLong(toUserId));
            om.setMsgId(message.getMsgId());
            om.setMsgType(message.getType().equals(MessageType.GROUP.name()) ? 1 : 0);
            om.setFromUserId(Long.parseLong(message.getFrom()));
            om.setContent(message.getContent());
            offlineMessageService.saveOfflineMessage(om);
        } catch (Exception e) {
            log.error("保存离线消息失败", e);
        }
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        log.info("新连接建立: {}", ctx.channel().remoteAddress());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        log.info("连接断开: {}", ctx.channel().remoteAddress());
        // 通过 OnlineManager 获取用户ID并移除
        String userId = onlineManager.getUserIdByChannel(ctx.channel());
        onlineManager.removeByChannel(ctx.channel());
        // 广播下线通知
        if (userId != null) {
            broadcastUserStatus(userId, MessageType.USER_OFFLINE);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("连接异常: {}", ctx.channel().remoteAddress(), cause);
        ctx.close();
    }
}
